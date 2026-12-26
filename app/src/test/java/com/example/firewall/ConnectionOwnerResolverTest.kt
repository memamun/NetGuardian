package com.example.firewall

import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.InetAddress
import java.net.InetSocketAddress

/**
 * Unit tests for [ConnectionOwnerResolver] — per-app log attribution must
 * identify the owning app when it safely can and keep the existing generic
 * label whenever it cannot, without ever throwing into the packet thread.
 */
class ConnectionOwnerResolverTest {

    private val fallback = AppAttribution("Restricted App", "Blocked Traffic")
    private val local = InetSocketAddress(InetAddress.getByName("10.1.10.1"), 40000)
    private val remote = InetSocketAddress(InetAddress.getByName("93.184.216.34"), 443)

    private var nowMs = 1_000_000L

    private fun resolver(
        uid: Int = 10123,
        packages: List<String>? = listOf("com.example.chat"),
        labels: Map<String, String> = mapOf("com.example.chat" to "Chat"),
        uidLookup: ((Int, InetSocketAddress, InetSocketAddress) -> Int)? = null,
        packagesForUid: ((Int) -> List<String>?)? = null,
        appLabel: ((String) -> String?)? = null
    ) = ConnectionOwnerResolver(
        uidLookup = uidLookup ?: { _, _, _ -> uid },
        packagesForUid = packagesForUid ?: { packages },
        appLabel = appLabel ?: { labels[it] },
        clockMs = { nowMs }
    )

    private fun resolve(
        resolver: ConnectionOwnerResolver,
        routed: Set<String> = setOf("com.example.chat", "com.example.mail"),
        protocol: Int = ConnectionOwnerResolver.PROTOCOL_TCP,
        localAddress: InetSocketAddress = local
    ) = resolver.resolve(protocol, localAddress, remote, routed, fallback)

    // --- Happy path ---

    @Test
    fun `uid with single package attributes to that app`() {
        assertEquals(AppAttribution("com.example.chat", "Chat"), resolve(resolver()))
    }

    @Test
    fun `udp dns flow attributes the same way`() {
        val dnsRemote = InetSocketAddress(InetAddress.getByName("8.8.8.8"), 53)
        val result = resolver().resolve(
            ConnectionOwnerResolver.PROTOCOL_UDP, local, dnsRemote,
            setOf("com.example.chat", "com.example.mail"), fallback
        )
        assertEquals(AppAttribution("com.example.chat", "Chat"), result)
    }

    @Test
    fun `missing label falls back to package name, not generic label`() {
        val result = resolve(resolver(labels = emptyMap()))
        assertEquals(AppAttribution("com.example.chat", "com.example.chat"), result)
    }

    @Test
    fun `single package trusted even when routed set is stale`() {
        // Mid-reconfigure the routed set may not yet contain the owner.
        val result = resolve(resolver(), routed = setOf("com.example.mail", "com.example.news"))
        assertEquals(AppAttribution("com.example.chat", "Chat"), result)
    }

    // --- Shared UID disambiguation ---

    @Test
    fun `shared uid attributes when exactly one package is routed`() {
        val result = resolve(
            resolver(
                packages = listOf("com.example.chat", "com.example.chat.helper"),
                labels = mapOf("com.example.chat" to "Chat")
            ),
            routed = setOf("com.example.chat", "com.example.mail")
        )
        assertEquals(AppAttribution("com.example.chat", "Chat"), result)
    }

    @Test
    fun `shared uid with two routed packages keeps fallback`() {
        val result = resolve(
            resolver(packages = listOf("com.example.chat", "com.example.mail")),
            routed = setOf("com.example.chat", "com.example.mail")
        )
        assertEquals(fallback, result)
    }

    @Test
    fun `shared uid with no routed package keeps fallback and does not guess single routed app`() {
        val result = resolve(
            resolver(packages = listOf("com.example.chat", "com.example.chat.helper")),
            routed = setOf("com.example.mail")
        )
        assertEquals(fallback, result)
    }

    // --- Lookup unavailable / failing ---

    @Test
    fun `invalid uid with multiple routed apps keeps fallback`() {
        val result = resolve(resolver(uid = ConnectionOwnerResolver.INVALID_UID))
        assertEquals(fallback, result)
    }

    @Test
    fun `invalid uid with exactly one routed app attributes to it`() {
        // Also covers API < 29, where the platform lookup is never called
        // and always reports INVALID_UID.
        val result = resolve(
            resolver(uid = ConnectionOwnerResolver.INVALID_UID),
            routed = setOf("com.example.chat")
        )
        assertEquals(AppAttribution("com.example.chat", "Chat"), result)
    }

    @Test
    fun `uid lookup throwing keeps fallback`() {
        // e.g. SecurityException when the caller is not the active VPN.
        val result = resolve(resolver(uidLookup = { _, _, _ -> throw SecurityException("not active VPN") }))
        assertEquals(fallback, result)
    }

    @Test
    fun `uid lookup throwing with single routed app still attributes`() {
        val result = resolve(
            resolver(uidLookup = { _, _, _ -> throw SecurityException("not active VPN") }),
            routed = setOf("com.example.chat")
        )
        assertEquals(AppAttribution("com.example.chat", "Chat"), result)
    }

    @Test
    fun `known uid without packages uses single routed app rule`() {
        val result = resolve(resolver(packages = null), routed = setOf("com.example.chat"))
        assertEquals(AppAttribution("com.example.chat", "Chat"), result)
    }

    @Test
    fun `package lookup throwing keeps fallback`() {
        val result = resolve(resolver(packagesForUid = { throw RuntimeException("pm died") }))
        assertEquals(fallback, result)
    }

    @Test
    fun `label lookup throwing falls back to package name`() {
        val result = resolve(resolver(appLabel = { throw RuntimeException("pm died") }))
        assertEquals(AppAttribution("com.example.chat", "com.example.chat"), result)
    }

    @Test
    fun `unsupported protocol keeps fallback without lookup`() {
        var lookups = 0
        val result = resolve(
            resolver(uidLookup = { _, _, _ -> lookups++; 10123 }),
            protocol = 1 // ICMP
        )
        assertEquals(fallback, result)
        assertEquals(0, lookups)
    }

    @Test
    fun `no routed apps keeps fallback when uid unknown`() {
        val result = resolve(
            resolver(uid = ConnectionOwnerResolver.INVALID_UID),
            routed = emptySet()
        )
        assertEquals(fallback, result)
    }

    // --- Caching (packet thread must not IPC per packet) ---

    @Test
    fun `same flow is served from cache`() {
        var lookups = 0
        val r = resolver(uidLookup = { _, _, _ -> lookups++; 10123 })
        assertEquals(AppAttribution("com.example.chat", "Chat"), resolve(r))
        assertEquals(AppAttribution("com.example.chat", "Chat"), resolve(r))
        assertEquals(1, lookups)
    }

    @Test
    fun `positive cache expires after ttl`() {
        var lookups = 0
        val r = resolver(uidLookup = { _, _, _ -> lookups++; 10123 })
        resolve(r)
        nowMs += 61_000L
        resolve(r)
        assertEquals(2, lookups)
    }

    @Test
    fun `negative result is cached briefly then retried`() {
        var lookups = 0
        val r = resolver(
            uidLookup = { _, _, _ ->
                lookups++
                if (lookups == 1) ConnectionOwnerResolver.INVALID_UID else 10123
            }
        )
        assertEquals(fallback, resolve(r))
        assertEquals(fallback, resolve(r))
        assertEquals(1, lookups)
        nowMs += 6_000L
        assertEquals(AppAttribution("com.example.chat", "Chat"), resolve(r))
        assertEquals(2, lookups)
    }

    @Test
    fun `routed set change does not serve stale flow attribution`() {
        var uid = ConnectionOwnerResolver.INVALID_UID
        val r = resolver(
            uidLookup = { _, _, _ -> uid },
            packages = listOf("com.example.mail"),
            labels = mapOf("com.example.chat" to "Chat", "com.example.mail" to "Mail")
        )
        // Only Chat routed: single-routed rule attributes to Chat.
        assertEquals(
            AppAttribution("com.example.chat", "Chat"),
            resolve(r, routed = setOf("com.example.chat"))
        )
        // Rules change and the same tuple now belongs to Mail: the cached
        // Chat attribution must not be reused under the new routed set.
        uid = 10456
        assertEquals(
            AppAttribution("com.example.mail", "Mail"),
            resolve(r, routed = setOf("com.example.chat", "com.example.mail"))
        )
    }

    @Test
    fun `identity lookups are cached across flows of same app`() {
        var packageLookups = 0
        var labelLookups = 0
        val r = resolver(
            packagesForUid = { packageLookups++; listOf("com.example.chat") },
            appLabel = { labelLookups++; "Chat" }
        )
        resolve(r, localAddress = InetSocketAddress(InetAddress.getByName("10.1.10.1"), 40001))
        resolve(r, localAddress = InetSocketAddress(InetAddress.getByName("10.1.10.1"), 40002))
        assertEquals(1, packageLookups)
        assertEquals(1, labelLookups)
    }
}
