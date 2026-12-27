package com.nelo.files.utils

import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileInputStream
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object SecurityUtils {

    /**
     * Calculează hash-ul SHA-256 al unui fișier pentru detectarea duplicatelor.
     */
    fun calculateSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { fis ->
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (fis.read(buffer).also { bytesRead = it } != -1) {
                digest.update(buffer, 0, bytesRead)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /**
     * Găsește fișierele duplicate dintr-o listă grupând după mărime și apoi SHA-256.
     */
    fun findDuplicates(files: List<File>): Map<String, List<File>> {
        val bySize = files.filter { it.isFile }.groupBy { it.length() }.filter { it.value.size > 1 }
        val duplicates = mutableMapOf<String, MutableList<File>>()
        for ((_, sameSizeFiles) in bySize) {
            for (file in sameSizeFiles) {
                val hash = runCatching { calculateSha256(file) }.getOrNull() ?: continue
                duplicates.getOrPut(hash) { mutableListOf() }.add(file)
            }
        }
        return duplicates.filter { it.value.size > 1 }
    }

    /**
     * Criptare locală AES-256-GCM pentru Vault (decriptarea se face strict în memorie).
     */
    fun encryptFileToVault(inputFile: File, outputFile: File, password: String) {
        val salt = ByteArray(16).apply { SecureRandom().nextBytes(this) }
        val iv = ByteArray(12).apply { SecureRandom().nextBytes(this) }
        val key = deriveKey(password, salt)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val plainBytes = inputFile.readBytes()
        val encrypted = cipher.doFinal(plainBytes)

        outputFile.outputStream().use { out ->
            out.write(salt)
            out.write(iv)
            out.write(encrypted)
        }
    }

    fun decryptFileFromVault(vaultFile: File, password: String): ByteArray {
        val allBytes = vaultFile.readBytes()
        val salt = allBytes.copyOfRange(0, 16)
        val iv = allBytes.copyOfRange(16, 28)
        val cipherBytes = allBytes.copyOfRange(28, allBytes.size)
        val key = deriveKey(password, salt)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        return cipher.doFinal(cipherBytes)
    }

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(password.toCharArray(), salt, 65536, 256)
        return SecretKeySpec(factory.generateSecret(spec).encoded, "AES")
    }

    /**
     * Ștergere securizată (File Shredder): suprascrie fișierul cu date aleatorii înainte de ștergere.
     */
    fun shredFile(file: File, passes: Int = 3): Boolean {
        if (!file.exists() || !file.isFile) return false
        val length = file.length()
        val random = SecureRandom()
        return runCatching {
            RandomAccessFile(file, "rws").use { raf ->
                val buffer = ByteArray(4096)
                repeat(passes) {
                    raf.seek(0)
                    var remaining = length
                    while (remaining > 0) {
                        random.nextBytes(buffer)
                        val toWrite = minOf(buffer.size.toLong(), remaining).toInt()
                        raf.write(buffer, 0, toWrite)
                        remaining -= toWrite
                    }
                }
            }
            file.delete()
        }.getOrDefault(false)
    }

    /**
     * Eliminare metadate EXIF (GPS, model telefon, autor) din fotografii.
     */
    fun stripExifMetadata(imageFile: File): Boolean {
        return runCatching {
            val exif = ExifInterface(imageFile.absolutePath)
            val tagsToRemove = listOf(
                ExifInterface.TAG_GPS_LATITUDE,
                ExifInterface.TAG_GPS_LONGITUDE,
                ExifInterface.TAG_GPS_LATITUDE_REF,
                ExifInterface.TAG_GPS_LONGITUDE_REF,
                ExifInterface.TAG_GPS_ALTITUDE,
                ExifInterface.TAG_MAKE,
                ExifInterface.TAG_MODEL,
                ExifInterface.TAG_ARTIST,
                ExifInterface.TAG_COPYRIGHT,
                ExifInterface.TAG_DATETIME
            )
            tagsToRemove.forEach { exif.setAttribute(it, null) }
            exif.saveAttributes()
            true
        }.getOrDefault(false)
    }
}
