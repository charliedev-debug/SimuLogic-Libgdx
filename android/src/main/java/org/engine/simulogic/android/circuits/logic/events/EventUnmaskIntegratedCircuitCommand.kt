package org.engine.simulogic.android.circuits.logic.events

import org.engine.simulogic.android.circuits.components.ics.CIntCircuit
import org.engine.simulogic.android.circuits.components.other.CGroup
import org.engine.simulogic.android.circuits.logic.ListNode
import org.engine.simulogic.android.circuits.tools.Command
import org.engine.simulogic.android.events.CollectableEntity
import org.engine.simulogic.android.events.CollisionDetector.CollisionItem
import org.engine.simulogic.android.events.MotionGestureListener

class EventUnmaskIntegratedCircuitCommand (private val gestureListener: MotionGestureListener) : Command() {

    override fun execute() {
        val data = mutableListOf<CIntCircuit>()
        val validItems = mutableListOf<CollectableEntity>()
        val innerIc = mutableListOf<CIntCircuit>()
        gestureListener.collisionDetector.selectedItems.forEach {node->
            if(node.subject is CIntCircuit){
                data.add(node.subject)
                validItems.add(node)
                // make all masked components visible
                node.subject.intCircuitConnection.forEach { circuit->
                    circuit.value.isVisible = true
                    if(circuit.value is CIntCircuit) {
                        innerIc.add(circuit.value)
                    }
                }
            }
        }
        if(validItems.isNotEmpty()) {
            gestureListener.collisionDetector.reset()
            gestureListener.collisionDetector.selectedItems.addAll(validItems)
            // delete all created integrated circuits
            gestureListener.delete()
            data.onEach { intCircuit ->
                gestureListener.collisionDetector.reset()
                val groupRef = intCircuit.groupRef
                //group all the IC items
                intCircuit.intCircuitConnection.forEach { circuit ->
                    gestureListener.collisionDetector.selectedItems.add(
                        CollectableEntity(
                            circuit,
                            circuit,
                            circuit.value
                        )
                    )
                    circuit.value.groupRef = null
                }
                intCircuit.groupRef = null
                groupRef?.resolve()
                gestureListener.insertGroup(intCircuit.getPosition())?.also {createdGroup->
                    groupRef?.insert(createdGroup)
                }
            }
            innerIc.onEach { ic->
                ic.intCircuitConnection.forEach {
                    it.value.isVisible = false
                }
            }
        }
        data.clear()
        validItems.clear()
        innerIc.clear()
    }
}
