package com.pineypiney.voxel_editor

import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Vec3i
import kotlin.math.abs

class SelectionArea {

	var minPos: BlockPos? = null
	var maxPos: BlockPos? = null

	fun minAndMax(): Pair<BlockPos, BlockPos>?{
		return if(minPos != null && maxPos != null) minPos!! to maxPos!!
		else null
	}

	fun iterator() = if(minPos != null && maxPos != null) BlockPos.iterate(minPos!!, maxPos!!) else null

	fun selectPos(pos: BlockPos) {
		// If no positions have been set then set the minPos
		if (minPos == null) minPos = pos
		else if (maxPos == null) setPositions(minPos!!, pos)
		else {
			// Otherwise replace the corner nearest to the new pos
			val minVec: Vec3i = minPos!!.subtract(pos)
			val maxVec: Vec3i = maxPos!!.subtract(pos)

			// Get the furthest away corner
			val x =  if (abs(minVec.x) < abs(maxVec.x)) maxPos!!.x else minPos!!.x
			val y =  if (abs(minVec.y) < abs(maxVec.y)) maxPos!!.y else minPos!!.y
			val z =  if (abs(minVec.z) < abs(maxVec.z)) maxPos!!.z else minPos!!.z

			setPositions(pos, BlockPos(x, y, z))
		}
	}

	fun setPositions(pos1: BlockPos, pos2: BlockPos) {
		minPos = BlockPos.min(pos1, pos2)
		maxPos = BlockPos.max(pos1, pos2)
	}

	fun clearSelection() {
		minPos = null
		maxPos = null
	}
}