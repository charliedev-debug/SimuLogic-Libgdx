package org.engine.simulogic.android.events
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.input.GestureDetector
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import org.engine.simulogic.android.SimulationLoop
import org.engine.simulogic.android.circuits.components.buttons.CPulseButton
import org.engine.simulogic.android.circuits.components.decorators.GridDecorator
import org.engine.simulogic.android.circuits.components.gates.CSignal
import org.engine.simulogic.android.circuits.components.interfaces.IUpdate
import org.engine.simulogic.android.circuits.components.lines.LineMarker
import org.engine.simulogic.android.circuits.components.other.CAnchor
import org.engine.simulogic.android.circuits.components.other.CGroup
import org.engine.simulogic.android.circuits.components.other.CLabel
import org.engine.simulogic.android.circuits.components.other.CPointer
import org.engine.simulogic.android.circuits.components.other.CRangeLine
import org.engine.simulogic.android.circuits.components.other.CRangeSelect
import org.engine.simulogic.android.circuits.logic.Connection
import org.engine.simulogic.android.circuits.logic.ConnectionManager
import org.engine.simulogic.android.circuits.logic.ListNode
import org.engine.simulogic.android.circuits.logic.SnapAlign
import org.engine.simulogic.android.circuits.storage.AutoSave
import org.engine.simulogic.android.circuits.tools.CommandHistory
import org.engine.simulogic.android.circuits.tools.CopyTool
import org.engine.simulogic.android.circuits.tools.CutTool
import org.engine.simulogic.android.circuits.tools.DataContainer
import org.engine.simulogic.android.circuits.tools.DeleteTool
import org.engine.simulogic.android.circuits.tools.GroupInsertCommand
import org.engine.simulogic.android.circuits.tools.GroupRemoveCommand
import org.engine.simulogic.android.circuits.tools.MoveCommand
import org.engine.simulogic.android.scene.PlayGroundScene
import kotlin.math.round


class MotionGestureListener(val camera:OrthographicCamera, private val connection: Connection, val collisionDetector: CollisionDetector,private val scene: PlayGroundScene): GestureDetector.GestureListener, IUpdate{

    private var initialZoom = 1f
    val rangeSelect = CRangeSelect(camera.position.x, camera.position.y,camera,Connection(),scene).apply { this@apply.connection.insertNode(ListNode(this@apply)) }
    val rectPointer = CPointer(SimulationLoop.CAMERA_WIDTH / 2f,SimulationLoop.CAMERA_HEIGHT / 2f,camera, connection, this,scene)
    val movePointer = Rectangle(0f,0f,200f,200f)
    private var touch = Vector3(0f, 0f, 0f)
    val commandHistory = CommandHistory()
    private val dataContainer = DataContainer()
    private val cutTool = CutTool(dataContainer, commandHistory)
    private val copyTool = CopyTool(dataContainer, connection, commandHistory)
    private val deleteTool = DeleteTool(dataContainer, connection, scene, commandHistory)
    private val connectionManager = ConnectionManager(connection, collisionDetector,commandHistory,scene)
    private var moveCommand = MoveCommand()
    private val snapAlign = SnapAlign()
    var gridDecorator:GridDecorator? = null
    var isPointerMoving = false
    var isZooming = false
    companion object {
         const val MIN_ZOOM_FACTOR = 0.6f
         const val MAX_ZOOM_FACTOR = 15.5f
        //move objects around and perform single element selection
        const val TOUCH_MODE = 1

        // no motion just interaction
        const val INTERACT_MODE = 2

        // multi-select and single element selection
        const val SELECTION_MODE = 3

        // wiring mode
        const val CONNECTION_MODE = 4

        //select a range of items
        const val RANGED_SELECTION_MODE = 5
    }

    fun setMode(mode:Int){
        collisionDetector.mode = mode
        collisionDetector.reset()
        if(mode == RANGED_SELECTION_MODE){
            rangeSelect.collisionDetector.reset()
            rangeSelect.updatePosition(rectPointer.getPosition())
            collisionDetector.containsRanged(rangeSelect)
            rangeSelect.adjustView()
            rangeSelect.isVisible = true
        }else{
            collisionDetector.reset()
            rangeSelect.reset()
            rangeSelect.isVisible = false
        }
    }

    fun cut(){
        dataContainer.mode = DataContainer.CUT
        if(collisionDetector.mode == RANGED_SELECTION_MODE){
            sendRangeItemsToDataContainer()
        }else {
            collisionDetector.selectedItems.forEach { item ->
                item.caller?.also { node->
                    dataContainer.insert(node)
                }

            }
        }
    }

    fun createAnchors(alignment: Int):List<CAnchor>{
        val anchorList = mutableListOf<CAnchor>()
        if(collisionDetector.mode == RANGED_SELECTION_MODE){
            rangeSelect.rangeItems.forEach {
                anchorList.add(CAnchor(it.caller.value,alignment))
            }
        }else{
            collisionDetector.selectedItems.forEach { item ->
                item.caller?.also { node ->
                    anchorList.add(CAnchor(node.value,alignment))
                }

            }
        }
        collisionDetector.reset()
        return anchorList
    }

    fun copy(){
        dataContainer.clear()
        dataContainer.mode = DataContainer.COPY
        if(collisionDetector.mode == RANGED_SELECTION_MODE){
            sendRangeItemsToDataContainer()
        }else {
            collisionDetector.selectedItems.forEach { item ->
                item.caller?.also { node ->
                    dataContainer.insert(node)
                }

            }
        }
    }

    fun paste(){
        if(dataContainer.mode == DataContainer.CUT) {
            cutTool.execute(rectPointer.getPosition().x,
                rectPointer.getPosition().y)
        }else if(dataContainer.mode == DataContainer.COPY){
                copyTool.execute(rectPointer.getPosition().x,
                    rectPointer.getPosition().y,scene)
        }
        dataContainer.clear()
        collisionDetector.reset()
        setMode(TOUCH_MODE)
        //  println("Data Size: ${connection.size()}")
    }

    fun delete(){
        if(collisionDetector.mode == RANGED_SELECTION_MODE){
            sendRangeItemsToDataContainer()
        }else {
            collisionDetector.selectedItems.forEach { item ->
                // it must be a line
                when (item.subject) {
                    is CSignal if item.subject.parent is LineMarker -> {
                        dataContainer.insert(ListNode(item.subject))
                    }
                    // must be a ranged line highlight marker
                    is CRangeLine if true -> {
                        dataContainer.insert(ListNode(item.subject))
                    }
                    // deletes the whole component
                    else -> {
                        item.caller?.also { caller ->
                            dataContainer.insert(caller)
                        }
                    }
                }
            }
        }
        deleteTool.execute()
        collisionDetector.reset()
        setMode(TOUCH_MODE)
    }

    fun zoomValue():Float{
        return camera.zoom
    }

    fun setCameraPosition(x:Float, y:Float){
        camera.position.set(x, y,0f)
    }

    fun setCameraZoom(zoom:Float){
        camera.zoom = zoom
    }

    fun origin(){
        camera.position.set(SimulationLoop.CAMERA_WIDTH / 2f, SimulationLoop.CAMERA_HEIGHT / 2f, 0f)
        camera.update()
        gridDecorator?.refresh = true
    }

    fun undo(){
        commandHistory.undo()
    }

    fun redo(){
        commandHistory.redo()
    }

    fun insertGroup(){
        if(collisionDetector.mode == RANGED_SELECTION_MODE) {
            sendRangeItemsToDataContainer()
            if (dataContainer.isNotEmpty()) {
                connection.insertNode(
                    ListNode(
                        CGroup(
                            rectPointer.getPosition().x,
                            rectPointer.getPosition().y,
                            200f,
                            200f,
                            camera,
                            connection,
                            scene
                        ).also { group ->
                            group.insert(dataContainer, rangeSelect)
                            group.gestureListener = this
                        }
                    ).also { node->
                        commandHistory.execute(GroupInsertCommand(node,connection))
                    }
                )

            }
        }else if(collisionDetector.mode == SELECTION_MODE){
            collisionDetector.selectedItems.forEach { item ->
                item.caller?.also { node ->
                    dataContainer.insert(node)
                }
            }
            if(dataContainer.isNotEmpty()) {
                connection.insertNode(
                    ListNode(
                        CGroup(
                            rectPointer.getPosition().x,
                            rectPointer.getPosition().y,
                            200f,
                            200f,
                            camera,
                            connection,
                            scene
                        ).also { group ->
                            group.insert(dataContainer)
                            group.gestureListener = this
                        }
                    ).also { node ->
                        commandHistory.execute(GroupInsertCommand(node, connection))
                    }
                )
            }
        }
        collisionDetector.reset()
        rangeSelect.reset()
        rangeSelect.isVisible = false
        dataContainer.clear()
        setMode(TOUCH_MODE)
    }

    fun insertGroup(position: Vector2): ListNode?{
        var createdGroupObject: ListNode? = null
        collisionDetector.selectedItems.forEach { item ->
            item.caller?.also { node ->
                dataContainer.insert(node)
            }

        }
        if(dataContainer.isNotEmpty()) {
            connection.insertNode(
                ListNode(
                    CGroup(
                        position.x,
                        position.y,
                        200f,
                        200f,
                        camera,
                        connection,
                        scene
                    ).also { group ->
                        group.insert(dataContainer)
                        group.gestureListener = this
                    }
                ).also { node ->
                    createdGroupObject = node
                    commandHistory.execute(GroupInsertCommand(node, connection))
                }
            )
        }
        collisionDetector.reset()
        return createdGroupObject
    }

    fun removeGroup(){
        collisionDetector.selectedItems.forEach { item ->
            if (item.subject is CGroup){
                item.subject.deleteChildrenOnDetach = false
                item.subject.dataContainer.onEach {
                    it.value.collidable = true
                }
                item.caller?.detachSelf()
                connection.removeNode(item.caller)
                commandHistory.execute(GroupRemoveCommand(item.caller!!, connection,false))
            }
        }
        collisionDetector.reset()
        rangeSelect.reset()
        rangeSelect.isVisible = false
        dataContainer.clear()
        setMode(TOUCH_MODE)
    }

    override fun update() {
       // rangeSelect.connection.update()
        rangeSelect.update()
        rectPointer.execute()
        connectionManager.resolveConnection()
    }

    private fun sendRangeItemsToDataContainer(){
        rangeSelect.rangeItems.forEach {
            if(it.subject is CRangeLine){
                dataContainer.insert(ListNode(it.subject.start))
            }else {
                dataContainer.insert(it.caller)
            }
        }
    }

    override fun pinch(
        initialPointer1: Vector2,
        initialPointer2: Vector2,
        pointer1: Vector2,
        pointer2: Vector2
    ): Boolean {
         val initialDistance = initialPointer1.dst(initialPointer2)
         val currentDistance = pointer1.dst(pointer2)
         val ratio = initialDistance / currentDistance
            camera.zoom  = initialZoom * ratio
            camera.zoom = MathUtils.clamp(camera.zoom, MIN_ZOOM_FACTOR, MAX_ZOOM_FACTOR)
            isZooming = true
        return true
    }

    override fun touchDown(x: Float, y: Float, pointer: Int, button: Int): Boolean {
        initialZoom = camera.zoom
        touch.set(x,y, 0f)
        camera.unproject(touch)
        rectPointer.updatePosition(touch.x, touch.y)
        moveCommand.newPosition.set(touch.x,touch.y)
        moveCommand.oldPosition.set(touch.x,touch.y)
        when (collisionDetector.mode) {
            INTERACT_MODE -> {
                collisionDetector.contains(rectPointer)?.also { collisionItem ->
                    collisionItem.subject.toggleAction()
                }
            }
            RANGED_SELECTION_MODE -> {
                rangeSelect.collisionDetector.contains(rectPointer)
            }
            TOUCH_MODE -> {
                rectPointer.selectedNode?.also { node ->
                    if (node.contains(rectPointer) == null) {
                        rectPointer.selectedNode?.selected = false
                        rectPointer.selectedNode = null
                    }
                }
            }
        }

        return false
    }

    override fun pinchStop() {
       initialZoom = camera.zoom
       isZooming = false
    }

    override fun pan(x: Float, y: Float, deltaX: Float, deltaY: Float): Boolean {
        touch.set(x,y, 0f)
        camera.unproject(touch)
        rectPointer.updatePosition(touch.x, touch.y)
        movePointer.setPosition(touch.x, touch.y)
        if(collisionDetector.mode == TOUCH_MODE) {
            if (collisionDetector.isNotEmpty()) {
                val snapCoordinates = snapAlign.getSnapCoordinates(touch)
                var hasMovement = false
                collisionDetector.selectedItems.forEach {
                    // to prevent teleportation move the object within a limited range
                    if (it.subject.selected) {
                        it.subject.also { subject ->
                            moveCommand.apply {
                                node = ListNode(subject)
                                when (subject) {
                                    is CGroup -> {
                                        snapAlign.getSnapCoordinates(
                                            touch.x - moveCommand.oldPosition.x,
                                            touch.y - moveCommand.oldPosition.y
                                        )
                                        subject.translate(snapCoordinates.x, snapCoordinates.y)
                                        newPosition.set(subject.getPosition())
                                        subject.update()
                                    }

                                    is CLabel, is CRangeLine -> {
                                        newPosition.set(snapCoordinates.x, snapCoordinates.y)
                                        subject.updatePosition(snapCoordinates.x, snapCoordinates.y)
                                        subject.update()
                                    }

                                    is CSignal -> {
                                        newPosition.set(snapCoordinates.x, snapCoordinates.y)
                                        subject.updatePosition(snapCoordinates.x, snapCoordinates.y)
                                        subject.snapAlignOriginPoints = true
                                    }

                                    else -> {
                                        newPosition.set(snapCoordinates.x, snapCoordinates.y)
                                        subject.updatePosition(snapCoordinates.x, snapCoordinates.y)
                                        subject.snapAlignOriginPoints = true
                                    }
                                }
                            }
                        }
                        hasMovement = true
                    }
                    if(!hasMovement){
                        camera.position.add(-deltaX * camera.zoom, deltaY * camera.zoom, 0f)
                        moveCommand.oldPosition.set(touch.x,touch.y)
                    }
                }
            } else {
                rectPointer.selectedNode = null
                camera.position.add(-deltaX * camera.zoom, deltaY * camera.zoom, 0f)
            }
        }else if(collisionDetector.mode == RANGED_SELECTION_MODE){
            if (rangeSelect.collisionDetector.isNotEmpty()) {
                val snapCoordinates = snapAlign.getSnapCoordinates(touch)
                rangeSelect.collisionDetector.selectedItems.forEach {
                    it.subject.also { subject ->
                        commandHistory.execute(MoveCommand().apply {
                            node = ListNode(subject)
                            newPosition.set(snapCoordinates.x, snapCoordinates.y)
                            oldPosition.set(subject.getPosition())
                        })
                        subject.updatePosition(snapCoordinates.x, snapCoordinates.y)
                        rangeSelect.update()
                    }
                }
                collisionDetector.containsRanged(rangeSelect)

            } else {
                camera.position.add(round(-deltaX * camera.zoom), round(deltaY * camera.zoom), 0f)
            }
        } else{
            camera.position.add(round(-deltaX*camera.zoom), round(deltaY*camera.zoom), 0f)
        }
        return  true
    }

    override fun tap(x: Float, y: Float, count: Int, button: Int): Boolean {
        isPointerMoving = true
        if(collisionDetector.mode == TOUCH_MODE) {
            collisionDetector.reset()
        }
        // for better editing experience handle on touch events when the finger is off the element
        if (collisionDetector.mode == TOUCH_MODE || collisionDetector.mode == SELECTION_MODE || collisionDetector.mode == CONNECTION_MODE) {
            collisionDetector.contains(rectPointer)?.also { collisionItem ->
                collisionItem.subject.selected = collisionItem.subject.selected.not()
                rectPointer.selectedNode = collisionItem.subject
                // this might be moved in the future
                snapAlign.getSnapCoordinates(touch).also { coord ->
                    moveCommand.oldPosition.set(coord.x, coord.y)
                }
            }

            if(collisionDetector.selectedItems.isNotEmpty()) {
                val item = collisionDetector.selectedItems[0]
                if (item.subject is CGroup) {
                    if (item.subject.collectableChildren) {
                        item.subject.childContains(rectPointer)?.also { childNode ->
                            collisionDetector.reset()
                            collisionDetector.selectedItems.add(childNode)
                            childNode.caller = childNode.node
                            rectPointer.selectedNode = childNode.subject
                            childNode.subject.selected = !childNode.subject.selected
                        }
                    }
                }
            }
        }
        //double tap to enable and disable groups
        if(count >= 2) {
            if (collisionDetector.selectedItems.isNotEmpty()) {
                val item = collisionDetector.selectedItems[0]
                when(item.subject){
                    is CGroup ->{
                        touch.set(x,y, 0f)
                        camera.unproject(touch)
                        rectPointer.updatePosition(touch.x, touch.y)
                        item.subject.collectableChildren = !item.subject.collectableChildren
                        if(item.subject.collectableChildren){
                            item.subject.selected = false
                            item.subject.childContains(rectPointer)?.also { childNode ->
                                collisionDetector.reset()
                                collisionDetector.selectedItems.add(childNode)
                                childNode.caller = childNode.node
                                rectPointer.selectedNode = childNode.subject
                                childNode.subject.selected = !childNode.subject.selected
                            }
                        }else{
                            item.subject.selected = true
                        }
                    }
                    is CPulseButton->{
                        item.subject.toggleAction()
                    }
                }
            }
        }


        //touch up event
        collisionDetector.selectedItems.forEach {
            if(it.subject is CPulseButton){
                it.subject.resetAction()
            }
        }
        return true
    }

    override fun longPress(x: Float, y: Float): Boolean {
        return false
    }

    override fun fling(velocityX: Float, velocityY: Float, button: Int): Boolean {

        return false
    }

    override fun panStop(x: Float, y: Float, pointer: Int, button: Int): Boolean {
        if(collisionDetector.mode == TOUCH_MODE){
            if(moveCommand.node != null) {
                commandHistory.execute(moveCommand)
            }
            collisionDetector.selectedItems.forEach {
                it.subject.also { subject ->
                    if (subject is CGroup) {
                        subject.resetPositionBuffers()
                    }
                }
            }
            // replace the old command to facilitate a new component or point
            moveCommand = MoveCommand()
        }
        AutoSave.dataChanged = true
        isPointerMoving = false
        return false
    }

    override fun zoom(initialDistance: Float, distance: Float): Boolean {
        return false
    }
}
