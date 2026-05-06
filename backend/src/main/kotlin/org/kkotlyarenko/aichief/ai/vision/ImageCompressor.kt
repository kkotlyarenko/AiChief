package org.kkotlyarenko.aichief.ai.vision

import java.awt.Graphics2D
import java.awt.Image
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import javax.imageio.ImageWriter

object ImageCompressor {
    fun tryCompress(bytes: ByteArray, maxDim: Int = 1024, quality: Float = 0.7f): ByteArray {
        return try {
            compressImage(bytes, maxDim, quality)
        } catch (e: Exception) {
            bytes
        }
    }

    private fun compressImage(input: ByteArray, maxDim: Int, quality: Float): ByteArray {
        val inStream = ByteArrayInputStream(input)
        val image = ImageIO.read(inStream) ?: return input

        val (w, h) = image.width to image.height
        val scale = if (w > maxDim || h > maxDim) {
            val ratio = maxOf(w.toDouble() / maxDim, h.toDouble() / maxDim)
            1.0 / ratio
        } else 1.0

        val newW = (w * scale).toInt().coerceAtLeast(1)
        val newH = (h * scale).toInt().coerceAtLeast(1)

        val scaled = BufferedImage(newW, newH, BufferedImage.TYPE_INT_RGB)
        val g: Graphics2D = scaled.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
        g.drawImage(image.getScaledInstance(newW, newH, Image.SCALE_SMOOTH), 0, 0, null)
        g.dispose()

        val baos = ByteArrayOutputStream()
        val writers: MutableIterator<ImageWriter> = ImageIO.getImageWritersByFormatName("jpg")
        if (!writers.hasNext()) {
            ImageIO.write(scaled, "jpg", baos)
            return baos.toByteArray()
        }

        val writer = writers.next()
        val ios = ImageIO.createImageOutputStream(baos)
        writer.output = ios
        val param: ImageWriteParam = writer.defaultWriteParam
        if (param.canWriteCompressed()) {
            param.compressionMode = ImageWriteParam.MODE_EXPLICIT
            param.compressionQuality = quality
        }
        writer.write(null, IIOImage(scaled, null, null), param)
        ios.close()
        writer.dispose()

        return baos.toByteArray()
    }
}
