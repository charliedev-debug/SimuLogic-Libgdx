package org.engine.simulogic.android.events

import org.engine.simulogic.android.circuits.algorithms.QuadTree
import org.engine.simulogic.android.circuits.components.CNode
import org.engine.simulogic.android.circuits.components.buttons.CPulseButton
import org.engine.simulogic.android.circuits.components.gates.CSignal
import org.engine.simulogic.android.circuits.components.lines.LineMarker
import org.engine.simulogic.android.circuits.components.other.CGroup
import org.engine.simulogic.android.circuits.components.other.CRangeLine
import org.engine.simulogic.android.circuits.components.other.CRangePoint
import org.engine.simulogic.android.circuits.components.other.CRangeSelect
import org.engine.simulogic.android.circuits.logic.Connection
import org.engine.simulogic.android.circuits.logic.ListNode
import org.engine.simulogic.android.scene.PlayGroundScene

class CollisionDetector(private val connection: Connection) {

    var selectedItems = mutableListOf<CollectableEntity>()
    var mode = MotionGestureListener.TOUCH_MODE
    var quadTreeInstance:QuadTree ? = null
    fun isNotEmpty(): Boolean {
        return selectedItems.isNotEmpty()
    }

    fun isEmpty(): Boolean {
        return selectedItems.isEmpty()
    }

    fun size(): Int {
        return selectedItems.size
    }

    private fun clear() {
        selectedItems.clear()
    }

    fun reset() {
        selectedItems.forEach {
            it.subject.selected = false
            it.caller?.value?.selected = false
            if(it.subject is CRangeLine){
                it.subject.reset()
            }else
            if(it.subject is CPulseButton){
                it.subject.resetAction()
            }
        }
        clear()
    }

    operator fun get(index: Int): CollectableEntity {
        return selectedItems[index]
    }

    fun containsRangedQ(rangeSelect: CRangeSelect, scene:PlayGroundScene){
        rangeSelect.rangeItems.forEach {
            it.subject.selected = false
        }
        rangeSelect.rangeItems.clear()
        quadTreeInstance?.release()
        QuadTree.build(connection,scene).also { quadTree ->
            quadTreeInstance = quadTree
            val collidedList = mutableListOf<ListNode>()
            quadTree.searchMultiple(rangeSelect.getBoundingBox(), collidedList)
            collidedList.onEach { collided ->
                val collidedObject = collided.value
                val node = collided.callingRef
                if (collidedObject !is CRangePoint && collidedObject != rangeSelect) {
                    node.value.selected = true
                    rangeSelect.rangeItems.add(CollisionItem(node, node.value))
                }
            }
        }
    }

    fun containsRanged(rangeSelect: CRangeSelect) {
        rangeSelect.rangeItems.forEach {
            it.subject.selected = false
        }
        rangeSelect.rangeItems.clear()
        connection.forEach { node ->
            val collectableEntity = node.value.contains(rangeSelect)
            val collidedObject = collectableEntity?.subject //node.value.contains(rangeSelect)
            if (collidedObject != null &&
                collidedObject !is CRangePoint &&
                collidedObject != rangeSelect && node.value !is CSignal && node.value !is CRangeLine) {
                node.value.selected = true
                rangeSelect.rangeItems.add(CollisionItem(node, collidedObject))
            }
        }

    }

   /* fun containsQ(entity: CNode,scene: PlayGroundScene):CollisionItem?{
        //remove the previous items and add the new item if Touch or interact mode
        if (mode == MotionGestureListener.TOUCH_MODE || mode == MotionGestureListener.INTERACT_MODE || mode == MotionGestureListener.RANGED_SELECTION_MODE) {
            selectedItems.forEach {
                it.subject.selected = false
            }
            reset()
        }

        quadTreeInstance?.release()
        QuadTree.build(connection,scene).also { quadTree ->
            quadTreeInstance = quadTree
            quadTree.searchSingle(entity.getBoundingBox())?.also {
                collided->
                val node = collided.callingRef
                val collidedObject = collided.value
                if (node.value.isVisible) {
                    // for connections only return touch events for input and output signals
                    when (mode) {
                        MotionGestureListener.CONNECTION_MODE if collidedObject is CSignal && collidedObject.parent !is LineMarker && node.value !is CGroup -> {
                            return CollisionItem(node, collidedObject).also { item ->
                                selectedItems.add()
                            }
                        }
                        MotionGestureListener.INTERACT_MODE, MotionGestureListener.TOUCH_MODE -> {
                            return CollisionItem(node, collidedObject).also { item ->
                                selectedItems.add(item)
                            }
                        }
                        MotionGestureListener.SELECTION_MODE if collidedObject !is CSignal -> {
                            return CollisionItem(node, collidedObject).also { item ->
                                selectedItems.add(item)
                            }
                        }
                        MotionGestureListener.RANGED_SELECTION_MODE -> {
                            return CollisionItem(node, collidedObject).also { item ->
                                selectedItems.add(item)
                            }
                        }
                    }
                }
            }
        }
        return null
    }*/

    fun contains(entity: CNode): CollisionItem? {
        //remove the previous items and add the new item if Touch or interact mode
        if (mode == MotionGestureListener.TOUCH_MODE || mode == MotionGestureListener.INTERACT_MODE || mode == MotionGestureListener.RANGED_SELECTION_MODE) {
            selectedItems.forEach {
                it.subject.selected = false
            }
            reset()
        }
        connection.forEach { node ->
            val collectableEntity = node.contains(entity)
            val collidedObject = collectableEntity?.subject
            if (collidedObject != null && node.value.isVisible) {
                collectableEntity.caller = node
                // for connections only return touch events for input and output signals
                when (mode) {
                    MotionGestureListener.CONNECTION_MODE if collidedObject is CSignal && /*collidedObject.parent !is LineMarker &&*/ node.value !is CGroup -> {
                        return CollisionItem(node, collidedObject).also { item ->
                            selectedItems.add(collectableEntity)
                        }
                    }
                    MotionGestureListener.INTERACT_MODE, MotionGestureListener.TOUCH_MODE -> {
                        return CollisionItem(node, collidedObject).also { item ->
                            selectedItems.add(collectableEntity)
                        }
                    }
                    MotionGestureListener.SELECTION_MODE if collidedObject !is CSignal -> {
                        return CollisionItem(node, collidedObject).also { item ->
                            selectedItems.add(collectableEntity)
                        }
                    }
                    MotionGestureListener.RANGED_SELECTION_MODE -> {
                        return CollisionItem(node, collidedObject).also { item ->
                            selectedItems.add(collectableEntity)
                        }
                    }
                }
            }
        }
        return null
    }

    data class CollisionItem(val caller: ListNode, val subject: CNode)
}
