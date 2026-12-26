package com.example.firewall

import java.net.InetSocketAddress

/** The app a blocked connection is attributed to in the connection log. */
data class AppAttribution(
    val packageName: String,
    val appName: String
)

/**
 * Best-effort per-app attribution for packets dropped by the VPN sinkhole.
 *
 * The packet itself carries no app identity, so on Android 10 (API 29)+ the
 * owning UID is resolved with
 * `ConnectivityManager.getConnectionOwnerUid(protocol, local, remote)`, which
 * the platform only answers for connections associated with the calling
 * app's own VpnService tunnel. The UID is then mapped to package(s) and a
 * display label. All platform calls are injected as lambdas so the selection
 * and caching logic stays unit-testable without Android.
 *
 * Safety properties:
 * - Never throws: a failed/unsupported lookup (including the
 *   SecurityException thrown when the caller is not the active VPN, e.g.
 *   during tunnel teardown) returns the caller-provided [fallback]
 *   attribution unchanged.
 * - Never guesses between apps: if a UID is shared by several packages,
 *   attribution only happens when exactly one of them is currently routed
 *   into the tunnel; otherwise the fallback label is kept.
 * - If the UID lookup is unavailable (API < 29) or finds no owner, traffic
 *   is attributed only when exactly one package is routed into the tunnel,
 *   in which case that package is the only possible source.
 * - Bounded caches keep the packet-processing thread from doing a binder
 *   IPC + PackageManager lookup for every dropped packet (retransmits of
 *   the same flow are cache hits). Negative results are cached briefly so
 *   a flow whose socket appears late can still be attributed.
 */
class ConnectionOwnerResolver(
    private val uidLookup: (protocol: Int, local: InetSocketAddress, remote: InetSocketAddress) -> Int,
    private val packagesForUid: (uid: Int) -> List<String>?,
    private val appLabel: (packageName: String) -> String?,
    private val clockMs: () -> Long = { System.currentTimeMillis() },
    private val maxFlowCacheEntries: Int = 256,
    private val positiveFlowTtlMs: Long = 60_000L,
    private val negativeFlowTtlMs: Long = 5_000L,
    private val identityCacheTtlMs: Long = 300_000L,
    private val maxIdentityCacheEntries: Int = 128
) {

    private data class FlowKey(
        val protocol: Int,
        val local: InetSocketAddress,
        val remote: InetSocketAddress,
        // Included so a rule change (different routed set) cannot serve a
        // stale attribution for a reused flow tuple.
        val routedPackages: Set<String>
    )

    private data class Cached<T>(val value: T, val expiresAtMs: Long)

    // Called from the single packet-processing thread; the lock only guards
    // the caches against any future additional caller.
    private val lock = Any()

    private val flowCache = object : LinkedHashMap<FlowKey, Cached<AppAttribution>>(16, 0.75f, true) {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<FlowKey, Cached<AppAttribution>>?
        ): Boolean = size > maxFlowCacheEntries
    }

    private val uidPackagesCache = object : LinkedHashMap<Int, Cached<List<String>>>(16, 0.75f, true) {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<Int, Cached<List<String>>>?
        ): Boolean = size > maxIdentityCacheEntries
    }

    private val labelCache = object : LinkedHashMap<String, Cached<String>>(16, 0.75f, true) {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<String, Cached<String>>?
        ): Boolean = size > maxIdentityCacheEntries
    }

    /**
     * Resolve the app owning the connection [local] -> [remote], or return
     * [fallback] when the owner cannot be determined unambiguously.
     *
     * [routedPackages] is the set of packages currently routed into the
     * tunnel (the only possible sources of dropped packets).
     */
    fun resolve(
        protocol: Int,
        local: InetSocketAddress,
        remote: InetSocketAddress,
        routedPackages: Set<String>,
        fallback: AppAttribution
    ): AppAttribution {
        // getConnectionOwnerUid only supports TCP/UDP and throws
        // IllegalArgumentException for anything else.
        if (protocol != PROTOCOL_TCP && protocol != PROTOCOL_UDP) return fallback

        synchronized(lock) {
            val now = clockMs()
            val key = FlowKey(protocol, local, remote, routedPackages)
            val cached = flowCache[key]
            if (cached != null) {
                if (now < cached.expiresAtMs) return cached.value
                flowCache.remove(key)
            }

            val (attribution, attributed) = resolveUncached(
                protocol, local, remote, routedPackages, fallback, now
            )
            val ttlMs = if (attributed) positiveFlowTtlMs else negativeFlowTtlMs
            flowCache[key] = Cached(attribution, now + ttlMs)
            return attribution
        }
    }

    /** Returns the attribution and whether a real app was identified. */
    private fun resolveUncached(
        protocol: Int,
        local: InetSocketAddress,
        remote: InetSocketAddress,
        routedPackages: Set<String>,
        fallback: AppAttribution,
        now: Long
    ): Pair<AppAttribution, Boolean> {
        val uid = try {
            uidLookup(protocol, local, remote)
        } catch (_: Exception) {
            // Includes SecurityException when not the active VPN.
            INVALID_UID
        }

        if (uid != INVALID_UID && uid >= 0) {
            val packages = packagesForUidCached(uid, now)
            if (packages.isNotEmpty()) {
                val selected = selectPackage(packages, routedPackages)
                // A known UID whose packages cannot be narrowed to one app
                // must not fall through to the single-routed-app guess:
                // the UID evidence contradicts it.
                return if (selected != null) {
                    attributionFor(selected, now) to true
                } else {
                    fallback to false
                }
            }
            // UID known but no package maps to it (e.g. a system UID):
            // fall through to the single-routed-app rule below.
        }

        val onlyRouted = routedPackages.singleOrNull()
        return if (onlyRouted != null) {
            attributionFor(onlyRouted, now) to true
        } else {
            fallback to false
        }
    }

    private fun selectPackage(packages: List<String>, routedPackages: Set<String>): String? {
        if (packages.size == 1) {
            // The UID maps to exactly one package; trust the platform's
            // socket-owner answer even if the routed set looks stale
            // (e.g. mid-reconfigure, or a shared-UID sibling is routed).
            return packages[0]
        }
        // Shared UID: only attribute when exactly one of its packages is
        // routed into the tunnel.
        return packages.filter { it in routedPackages }.singleOrNull()
    }

    private fun packagesForUidCached(uid: Int, now: Long): List<String> {
        val cached = uidPackagesCache[uid]
        if (cached != null) {
            if (now < cached.expiresAtMs) return cached.value
            uidPackagesCache.remove(uid)
        }
        val packages = try {
            packagesForUid(uid)
        } catch (_: Exception) {
            null
        }?.filter { it.isNotBlank() }?.distinct().orEmpty()
        // Only cache positive results; an empty answer may become valid
        // after an install and is already rate-limited by the flow cache.
        if (packages.isNotEmpty()) {
            uidPackagesCache[uid] = Cached(packages, now + identityCacheTtlMs)
        }
        return packages
    }

    private fun attributionFor(packageName: String, now: Long): AppAttribution {
        val cached = labelCache[packageName]
        if (cached != null) {
            if (now < cached.expiresAtMs) return AppAttribution(packageName, cached.value)
            labelCache.remove(packageName)
        }
        val label = try {
            appLabel(packageName)
        } catch (_: Exception) {
            null
        }?.takeIf { it.isNotBlank() }
        if (label != null) {
            labelCache[packageName] = Cached(label, now + identityCacheTtlMs)
        }
        // Package name is still a real identity when no label is available.
        return AppAttribution(packageName, label ?: packageName)
    }

    companion object {
        /** Mirrors `android.os.Process.INVALID_UID`. */
        const val INVALID_UID = -1

        /** Mirrors `android.system.OsConstants.IPPROTO_TCP`. */
        const val PROTOCOL_TCP = 6

        /** Mirrors `android.system.OsConstants.IPPROTO_UDP`. */
        const val PROTOCOL_UDP = 17
    }
}
