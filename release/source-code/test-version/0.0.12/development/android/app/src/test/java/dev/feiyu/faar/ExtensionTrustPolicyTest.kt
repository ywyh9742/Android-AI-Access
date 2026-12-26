package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64

class ExtensionTrustPolicyTest {
    private val artifact = "FAAR extension test artifact".toByteArray()
    private val pair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()

    private fun signedManifest(
        bytes: ByteArray = artifact,
        minApi: String = "1.0.0",
        maxApi: String = "2.0.0",
        requested: List<String> = listOf("android.device.snapshot")
    ): ExtensionManifest {
        val unsigned = ExtensionManifest(
            id = "sample.adapter",
            version = "1.2.0",
            minFaarApi = minApi,
            maxFaarApi = maxApi,
            artifactSha256 = ExtensionTrustPolicy.sha256(bytes),
            signerId = "test-signer",
            requestedCapabilities = requested,
            signatureBase64 = ""
        )
        val signature = Signature.getInstance("SHA256withRSA").run {
            initSign(pair.private)
            update(ExtensionTrustPolicy.canonicalPayload(unsigned).toByteArray(Charsets.UTF_8))
            sign()
        }
        return unsigned.copy(signatureBase64 = Base64.getEncoder().encodeToString(signature))
    }

    private fun policy() = ExtensionTrustPolicy(
        runtimeApiVersion = "1.5.0",
        trustedSigners = mapOf("test-signer" to pair.public),
        supportedCapabilityIds = setOf("android.device.snapshot")
    )

    @Test
    fun verifiesTrustedSignedArtifact() {
        val result = policy().verify(signedManifest(), artifact)
        assertEquals(ExtensionVerificationStatus.VERIFIED, result.status)
        assertEquals(ExtensionTrustPolicy.sha256(artifact), result.artifactSha256)
    }

    @Test
    fun rejectsArtifactTampering() {
        val manifest = signedManifest()
        val result = policy().verify(manifest, "modified".toByteArray())
        assertEquals(ExtensionVerificationStatus.REJECTED, result.status)
        assertTrue(result.reason.contains("hash"))
    }

    @Test
    fun rejectsUntrustedSignerAndUnsupportedCapability() {
        val untrusted = signedManifest().copy(signerId = "unknown")
        assertEquals(ExtensionVerificationStatus.REJECTED, policy().verify(untrusted, artifact).status)
        val unsupported = signedManifest(requested = listOf("android.root.shell"))
        assertEquals(ExtensionVerificationStatus.REJECTED, policy().verify(unsupported, artifact).status)
    }

    @Test
    fun rejectsIncompatibleApiAndMalformedVersions() {
        assertEquals(ExtensionVerificationStatus.REJECTED,
            policy().verify(signedManifest(minApi = "2.0.0", maxApi = "3.0.0"), artifact).status)
        assertEquals(ExtensionVerificationStatus.REJECTED,
            policy().verify(signedManifest().copy(version = "latest"), artifact).status)
    }

    @Test
    fun signatureBindsDeclaredPermissionsAndCompatibilityRange() {
        val manifest = signedManifest()
        val changed = manifest.copy(requestedCapabilities = listOf("android.device.snapshot", "android.root.shell"))
        assertNotEquals(
            ExtensionTrustPolicy.canonicalPayload(manifest),
            ExtensionTrustPolicy.canonicalPayload(changed)
        )
        assertEquals(ExtensionVerificationStatus.REJECTED, policy().verify(changed, artifact).status)
    }


    @Test
    fun trustPolicySnapshotsCallerOwnedTrustConfiguration() {
        val signers = mutableMapOf("test-signer" to pair.public)
        val capabilities = mutableSetOf("android.device.snapshot")
        val stablePolicy = ExtensionTrustPolicy("1.5.0", signers, capabilities)
        signers.clear()
        capabilities.clear()

        assertEquals(
            ExtensionVerificationStatus.VERIFIED,
            stablePolicy.verify(signedManifest(), artifact).status
        )
    }

    @Test
    fun semanticVersionPrecedenceHandlesPrereleaseAndBuildMetadata() {
        val prereleasePolicy = ExtensionTrustPolicy(
            runtimeApiVersion = "1.0.0-rc.10",
            trustedSigners = mapOf("test-signer" to pair.public),
            supportedCapabilityIds = setOf("android.device.snapshot")
        )
        val rc2Compatibility = prereleasePolicy.verify(
            signedManifest(minApi = "1.0.0-rc.2", maxApi = "1.0.0"), artifact
        )
        assertEquals("Unexpected rejection: ${rc2Compatibility.reason}",
            ExtensionVerificationStatus.VERIFIED, rc2Compatibility.status)
        assertEquals(ExtensionVerificationStatus.REJECTED,
            prereleasePolicy.verify(signedManifest(minApi = "1.0.0-rc.11", maxApi = "1.0.0"), artifact).status)

        val buildMetadataPolicy = ExtensionTrustPolicy(
            runtimeApiVersion = "1.5.0+runtime.2",
            trustedSigners = mapOf("test-signer" to pair.public),
            supportedCapabilityIds = setOf("android.device.snapshot")
        )
        assertEquals(ExtensionVerificationStatus.VERIFIED,
            buildMetadataPolicy.verify(
                signedManifest(minApi = "1.5.0+manifest.1", maxApi = "1.5.0+manifest.9"), artifact
            ).status)
    }

    @Test
    fun rejectsInvalidPrereleaseNumericIdentifiersAndSignerIds() {
        val invalidNumericPrerelease = policy().verify(
            signedManifest().copy(version = "1.2.0-rc.01"), artifact
        )
        assertEquals("Invalid numeric prerelease was accepted: ${invalidNumericPrerelease.reason}",
            ExtensionVerificationStatus.REJECTED, invalidNumericPrerelease.status)
        assertEquals(ExtensionVerificationStatus.REJECTED,
            policy().verify(signedManifest().copy(signerId = "../test-signer"), artifact).status)
        assertEquals(ExtensionVerificationStatus.REJECTED,
            policy().verify(signedManifest().copy(signatureBase64 = " "), artifact).status)
    }

}
