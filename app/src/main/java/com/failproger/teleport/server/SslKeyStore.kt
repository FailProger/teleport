package com.failproger.teleport.server

import android.content.Context
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo
import org.bouncycastle.asn1.x509.Time
import org.bouncycastle.cert.X509v3CertificateBuilder
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.io.File
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.SecureRandom
import java.util.Date
import android.util.Log

fun createSslKeyStore(context: Context): KeyStore {
    val keyStoreFile = File(context.cacheDir, "keystore.p12")

    // Пробуем загрузить, если файл есть
    if (keyStoreFile.exists()) {
        try {
            return KeyStore.getInstance("PKCS12").apply {
                keyStoreFile.inputStream().use { fis -> load(fis, "123456".toCharArray()) }
            }
        } catch (e: Exception) {
            Log.w("KeyStore", "Failed to load existing keystore, recreating", e)
            keyStoreFile.delete() // Удаляем битый файл
        }
    }

    // Генерируем ключи
    val keyPairGen = KeyPairGenerator.getInstance("RSA")
    keyPairGen.initialize(2048, SecureRandom())
    val keyPair = keyPairGen.generateKeyPair()

    // Данные сертификата
    val dn = X500Name("CN=localhost, OU=Unknown, O=Unknown, L=Unknown, ST=Unknown, C=Unknown")
    val notBefore = Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)
    val notAfter = Date(System.currentTimeMillis() + 365 * 24 * 60 * 60 * 1000L)
    val publicKeyInfo = SubjectPublicKeyInfo.getInstance(keyPair.public.encoded)

    // Строим сертификат
    val certBuilder = X509v3CertificateBuilder(
        dn,
        BigInteger.valueOf(System.currentTimeMillis()),
        Time(notBefore),
        Time(notAfter),
        dn,
        publicKeyInfo
    )

    val signer = JcaContentSignerBuilder("SHA256WithRSA").build(keyPair.private)
    val certificate = JcaX509CertificateConverter().getCertificate(certBuilder.build(signer))

    // Создаём PKCS12 хранилище и сохраняем
    val keyStore = KeyStore.getInstance("PKCS12")
    keyStore.load(null, null)
    keyStore.setKeyEntry("sampleAlias", keyPair.private, "foobar".toCharArray(), arrayOf(certificate))
    keyStore.store(keyStoreFile.outputStream(), "123456".toCharArray())

    return keyStore
}