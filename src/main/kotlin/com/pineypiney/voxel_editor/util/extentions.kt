package com.pineypiney.voxel_editor.util

import java.io.OutputStream
import java.nio.charset.Charset

fun OutputStream.writeInt(int: Int, bigEndian: Boolean = false){
	if(bigEndian){
		write((int shr 24) and 255)
		write((int shr 16) and 255)
		write((int shr 8) and 255)
		write(int and 255)
	}
	else {
		write(int and 255)
		write((int shr 8) and 255)
		write((int shr 16) and 255)
		write((int shr 24) and 255)
	}
}

fun OutputStream.write(string: String, charset: Charset = Charsets.ISO_8859_1){
	val bytes = charset.encode(string)
	if(bytes.hasArray()) write(bytes.array())
	else {
		val array = ByteArray(bytes.capacity())
		bytes.get(array)
		write(array)
	}
}