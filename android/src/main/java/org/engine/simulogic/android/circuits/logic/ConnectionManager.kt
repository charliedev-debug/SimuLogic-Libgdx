package org.engine.simulogic.android.circuits.logic
import org.engine.simulogic.android.circuits.components.CTypes
import org.engine.simulogic.android.circuits.components.gates.CSignal
import org.engine.simulogic.android.circuits.components.lines.LineMarker
import org.engine.simulogic.android.circuits.tools.CommandHistory
import org.engine.simulogic.android.circuits.tools.ConnectionCommand
import org.engine.simulogic.android.events.CollisionDetector
import org.engine.simulogic.android.events.MotionGestureListener
import org.engine.simulogic.android.scene.PlayGroundScene

class ConnectionManager(
    private val connection: Connection,
    private val collisionDetector: CollisionDetector,
    private val commandHistory: CommandHistory,
    private val scene: PlayGroundScene
) {
    private val validationMap = mutableMapOf<CTypes, List<CTypes>>()

    init {
        validationMap[CTypes.SIGNAL_IN] = listOf(CTypes.SIGNAL_OUT, CTypes.Q_SIGNAL_OUT, CTypes.Q_NOT_SIGNAL_OUT, CTypes.SIGNAL_RANGE_POINT,
            CTypes.C_SIGNAL_OUT, CTypes.S_SIGNAL_OUT)
        validationMap[CTypes.SIGNAL_OUT] =
            listOf(CTypes.SIGNAL_IN, CTypes.D_SIGNAL_IN, CTypes.E_SIGNAL_IN, CTypes.CLK_SIGNAL_IN, CTypes.T_SIGNAL_IN,
                CTypes.S_SIGNAL_IN, CTypes.R_SIGNAL_IN,CTypes.K_SIGNAL_IN,
                CTypes.J_SIGNAL_IN)
        validationMap[CTypes.E_SIGNAL_IN] = listOf(CTypes.SIGNAL_OUT, CTypes.Q_SIGNAL_OUT, CTypes.Q_NOT_SIGNAL_OUT, CTypes.C_SIGNAL_OUT,CTypes.S_SIGNAL_OUT)
        validationMap[CTypes.D_SIGNAL_IN] = listOf(CTypes.SIGNAL_OUT, CTypes.Q_SIGNAL_OUT, CTypes.Q_NOT_SIGNAL_OUT, CTypes.C_SIGNAL_OUT,CTypes.S_SIGNAL_OUT)
        validationMap[CTypes.CLK_SIGNAL_IN] = listOf(CTypes.SIGNAL_OUT, CTypes.Q_SIGNAL_OUT, CTypes.Q_NOT_SIGNAL_OUT, CTypes.C_SIGNAL_OUT,CTypes.S_SIGNAL_OUT)
        validationMap[CTypes.T_SIGNAL_IN] = listOf(CTypes.SIGNAL_OUT, CTypes.Q_SIGNAL_OUT, CTypes.Q_NOT_SIGNAL_OUT, CTypes.C_SIGNAL_OUT,CTypes.S_SIGNAL_OUT)
        validationMap[CTypes.S_SIGNAL_IN] = listOf(CTypes.SIGNAL_OUT, CTypes.Q_SIGNAL_OUT, CTypes.Q_NOT_SIGNAL_OUT, CTypes.C_SIGNAL_OUT,CTypes.S_SIGNAL_OUT)
        validationMap[CTypes.R_SIGNAL_IN] = listOf(CTypes.SIGNAL_OUT, CTypes.Q_SIGNAL_OUT, CTypes.Q_NOT_SIGNAL_OUT, CTypes.C_SIGNAL_OUT,CTypes.S_SIGNAL_OUT)
        validationMap[CTypes.J_SIGNAL_IN] = listOf(CTypes.SIGNAL_OUT, CTypes.Q_SIGNAL_OUT, CTypes.Q_NOT_SIGNAL_OUT, CTypes.C_SIGNAL_OUT,CTypes.S_SIGNAL_OUT)
        validationMap[CTypes.K_SIGNAL_IN] = listOf(CTypes.SIGNAL_OUT, CTypes.Q_SIGNAL_OUT, CTypes.Q_NOT_SIGNAL_OUT, CTypes.C_SIGNAL_OUT,CTypes.S_SIGNAL_OUT)
        validationMap[CTypes.Q_SIGNAL_OUT] =
            listOf(CTypes.SIGNAL_IN, CTypes.D_SIGNAL_IN, CTypes.E_SIGNAL_IN, CTypes.T_SIGNAL_IN,
                CTypes.CLK_SIGNAL_IN, CTypes.S_SIGNAL_IN, CTypes.R_SIGNAL_IN,CTypes.K_SIGNAL_IN,
                CTypes.J_SIGNAL_IN)
        validationMap[CTypes.Q_NOT_SIGNAL_OUT] =
            listOf(CTypes.SIGNAL_IN, CTypes.D_SIGNAL_IN, CTypes.E_SIGNAL_IN, CTypes.T_SIGNAL_IN,
                CTypes.CLK_SIGNAL_IN, CTypes.S_SIGNAL_IN, CTypes.R_SIGNAL_IN,CTypes.K_SIGNAL_IN,
                CTypes.J_SIGNAL_IN)
        validationMap[CTypes.S_SIGNAL_OUT] =
            listOf(CTypes.SIGNAL_IN, CTypes.D_SIGNAL_IN, CTypes.E_SIGNAL_IN, CTypes.CLK_SIGNAL_IN, CTypes.T_SIGNAL_IN,
                CTypes.S_SIGNAL_IN, CTypes.R_SIGNAL_IN,CTypes.K_SIGNAL_IN,
                CTypes.J_SIGNAL_IN)
        validationMap[CTypes.C_SIGNAL_OUT] =
            listOf(CTypes.SIGNAL_IN, CTypes.D_SIGNAL_IN, CTypes.E_SIGNAL_IN, CTypes.CLK_SIGNAL_IN, CTypes.T_SIGNAL_IN,
                CTypes.S_SIGNAL_IN, CTypes.R_SIGNAL_IN,CTypes.K_SIGNAL_IN,
                CTypes.J_SIGNAL_IN)
        validationMap[CTypes.SIGNAL_RANGE_POINT] = listOf(CTypes.SIGNAL_IN, CTypes.E_SIGNAL_IN, CTypes.D_SIGNAL_IN,
            CTypes.T_SIGNAL_IN, CTypes.CLK_SIGNAL_IN, CTypes.S_SIGNAL_IN, CTypes.R_SIGNAL_IN,CTypes.K_SIGNAL_IN,
            CTypes.J_SIGNAL_IN)
    }

    fun resolveConnection() {
        if (collisionDetector.mode == MotionGestureListener.CONNECTION_MODE && collisionDetector.size() >= 2) {
            val a = collisionDetector[0]
            val b = collisionDetector[1]

            // only signals can make connections
            if (!(a.subject is CSignal && b.subject is CSignal)){
                collisionDetector.reset()
                return
            }

            /*if(a.subject.type == CTypes.SIGNAL_RANGE_POINT || b.subject.type == CTypes.SIGNAL_RANGE_POINT){
              //  return
            }*/

            // ignore lineMarker signals
          /*  if (a.subject.parent is LineMarker || b.subject.parent is LineMarker){
                collisionDetector.reset()
                return
            }*/

            if (validationMap[a.subject.type]?.contains(b.subject.type) == false){
                collisionDetector.reset()
                return
            }

            if(a.subject.type == CTypes.SIGNAL_RANGE_POINT && a.subject.parent !is LineMarker){
                collisionDetector.reset()
                 return
            }

            if(b.subject.type == CTypes.SIGNAL_RANGE_POINT && b.subject.parent !is LineMarker){
                collisionDetector.reset()
                return
            }

            if (a.subject.type == CTypes.SIGNAL_OUT || a.subject.type == CTypes.Q_SIGNAL_OUT || a.subject.type == CTypes.Q_NOT_SIGNAL_OUT || a.subject.type == CTypes.C_SIGNAL_OUT || a.subject.type == CTypes.S_SIGNAL_OUT) {
                connection.insertConnection(
                    a.caller!!,
                    b.caller!!,
                    a.subject.signalIndex,
                    b.subject.signalIndex,
                    scene
                ).also { marker->
                    commandHistory.execute(ConnectionCommand(marker))
                }
            } else {
                /*Cover the range signal edge cases*/
                if(b.subject.type == CTypes.SIGNAL_RANGE_POINT){
                    connection.insertConnection(
                        b.caller!!,
                        ListNode(b.subject),
                        a.caller!!,
                        b.subject.signalIndex,
                        a.subject.signalIndex,
                        scene
                    ).also { marker->
                        if(b.subject.parent is LineMarker){
                            marker.colorSignalOnPallete = (b.subject.parent as LineMarker).colorSignalOnPallete
                            marker.colorSignalOffPallete = (b.subject.parent as LineMarker).colorSignalOffPallete
                        }
                        commandHistory.execute(ConnectionCommand(marker))
                    }
                }else if(a.subject.type == CTypes.SIGNAL_RANGE_POINT){
                    connection.insertConnection(
                          a.caller!!,
                        ListNode(a.subject),
                        b.caller!!,
                        a.subject.signalIndex,
                        b.subject.signalIndex,
                        scene
                    ).also { marker->
                        if(a.subject.parent is LineMarker){
                            marker.colorSignalOnPallete = (a.subject.parent as LineMarker).colorSignalOnPallete
                            marker.colorSignalOffPallete = (a.subject.parent as LineMarker).colorSignalOffPallete
                        }
                        commandHistory.execute(ConnectionCommand(marker))
                    }
                }else{
                    connection.insertConnection(
                        b.caller!!,
                        a.caller!!,
                        b.subject.signalIndex,
                        a.subject.signalIndex,
                        scene
                    ).also { marker->
                        commandHistory.execute(ConnectionCommand(marker))
                    }
                }
            }

            collisionDetector.selectedItems.forEach {
                it.subject.apply {
                    selected = false
                }
            }
            collisionDetector.reset()
        }
    }

}
