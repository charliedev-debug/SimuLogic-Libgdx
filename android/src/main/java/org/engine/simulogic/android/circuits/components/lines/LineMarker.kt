package org.engine.simulogic.android.circuits.components.lines

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import org.engine.simulogic.android.circuits.algorithms.WirePathRouter
import org.engine.simulogic.android.circuits.components.CDefaults
import org.engine.simulogic.android.circuits.components.CDefaults.Companion.LINE_MARKER_ACTIVE
import org.engine.simulogic.android.circuits.components.CDefaults.Companion.LINE_MARKER_INACTIVE
import org.engine.simulogic.android.circuits.components.CDefaults.Companion.SIGNAL_ACTIVE_COLOR
import org.engine.simulogic.android.circuits.components.CNode
import org.engine.simulogic.android.circuits.components.CTypes
import org.engine.simulogic.android.circuits.components.gates.CSignal
import org.engine.simulogic.android.circuits.components.interfaces.ICollidable
import org.engine.simulogic.android.circuits.components.interfaces.IUpdate
import org.engine.simulogic.android.circuits.components.other.CRangeLine
import org.engine.simulogic.android.circuits.components.other.Pallete
import org.engine.simulogic.android.circuits.logic.Connection
import org.engine.simulogic.android.circuits.logic.ListNode
import org.engine.simulogic.android.circuits.theme.EnvironmentTheme
import org.engine.simulogic.android.events.CollectableEntity
import org.engine.simulogic.android.scene.Entity
import org.engine.simulogic.android.scene.LayerEnums
import org.engine.simulogic.android.scene.PlayGroundScene
import kotlin.math.abs
import kotlin.math.sign

class LineMarker(
    val scene: PlayGroundScene,
    val from: ListNode,
    val to: ListNode,
    var signalFrom: Int,
    val signalTo: Int,
    var index: Int = 0,
    var linePointCountX: Int = CDefaults.linePointCountX,
    var linePointCountY: Int = CDefaults.linePointCountY
) : Entity(), ICollidable,
    IUpdate {
    private val lines = mutableListOf<CLine>()
    private val lineRect = mutableListOf<CRangeLine>()
     var colorSignalOnPallete: Pallete? = null
     var colorSignalOffPallete: Pallete? = null
    var markerActive = false
    var hasParentMarker = false
    var previousFromPosition = Vector2(Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY)
    var previousToPosition = Vector2(Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY)
    var autoCorrectNodeEnabled = true
    init {
        if(from.value is CSignal){
            from.value.isLineMarkerSource = true
        }
        if(to.value is CSignal){
            to.value.isLineMarkerSource = true
        }
    }
    companion object{
        const val FROM_SIGNAL = 0
        const val FROM_COMPONENT = 1
        fun getNodeOriginFromStatic(node: ListNode): ListNode? {
            if (node.value !is CSignal) {
                return node
            } else {
                var parent = node.value as CSignal
                while (parent.parent != null && parent.parent is LineMarker) {
                    val origin = (parent.parent as LineMarker)
                    if (origin.from.value is CSignal) {
                        parent = origin.from.value as CSignal
                    } else {
                        return origin.from
                    }
                }
                return null
            }
        }
    }
    /*Connections can be made in 2 ways:-
    * 1. Through components with inputs and outputs.
    * 2. Through already established connection nodes. Acting like an extension.
    * */
    fun initialize(scene: PlayGroundScene) {
        val signalFrom = if(isSourceSignal()) from.value else from.value.signals[signalFrom]
        val signalTo = if(isDestinationSignal()) to.value else to.value.signals[signalTo]
        val pFrom = signalFrom.getPosition()
        val pTo = signalTo.getPosition()
        val distanceX = pTo.x - pFrom.x
        val distanceY = pTo.y - pFrom.y
        val maxDistanceBetweenX = distanceX / (linePointCountX + 1)
        val maxDistanceBetweenY = distanceY / (linePointCountY + 1)
        var signalIndex = 0
        val fromSignY = sign(pTo.y - pFrom.y)

        signals.add(
            CSignal(
                pFrom.x,
                pFrom.y,
                CTypes.SIGNAL_RANGE_POINT,
                signalIndex++,
                scene
            ).apply {
                parent = this@LineMarker
            })

        for (i in 1..linePointCountX) {
            val x = pFrom.x + maxDistanceBetweenX * (i - 1)
            val y = pFrom.y
            signals.add(
                CSignal(
                    x,
                    y + from.value.getHeight() * fromSignY,
                    CTypes.SIGNAL_RANGE_POINT,
                    signalIndex++,
                    scene
                ).apply {
                    parent = this@LineMarker
                })
        }

        for (i in 0..linePointCountY) {
            val y = pFrom.y + maxDistanceBetweenY * i
            val x = pTo.x
            signals.add(
                CSignal(
                    x,
                    y + from.value.getHeight() * fromSignY,
                    CTypes.SIGNAL_RANGE_POINT,
                    signalIndex++,
                    scene
                ).apply {
                    parent = this@LineMarker
                })
        }

        createMarker(scene)
        previousFromPosition.set(from.value.getPosition())
        previousToPosition.set(to.value.getPosition())
    }

    fun initialize(scene: PlayGroundScene, connection: Connection) {
        val signalFrom = if(isSourceSignal()) from.value else from.value.signals[signalFrom]
        val signalTo = if(isDestinationSignal()) to.value else to.value.signals[signalTo]

        val countPoint = linePointCountX + linePointCountY

        val diffX = signalFrom.getPosition().x - signalTo.getPosition().x
        val diffY = signalFrom.getPosition().y - signalTo.getPosition().y
        var signalIndex = 0
        signals.add(
            CSignal(
                signalFrom.getPosition().x,
                signalFrom.getPosition().y,
                CTypes.SIGNAL_RANGE_POINT,
                signalIndex,
                scene
            ).apply {
                parent = this@LineMarker
            })


        if(abs(diffX) > abs(diffY)){
            signalIndex++
            for (i in 0 until countPoint){
                signals.add(
                    CSignal(
                        signalTo.getPosition().x,
                        signalFrom.getPosition().y,
                        CTypes.SIGNAL_RANGE_POINT,
                        signalIndex++,
                        scene
                    ).apply {
                        parent = this@LineMarker
                    })
            }
        }else{
            signalIndex++
            for (i in 0 until countPoint){
                signals.add(
                    CSignal(
                        signalFrom.getPosition().x,
                        signalTo.getPosition().y,
                        CTypes.SIGNAL_RANGE_POINT,
                        signalIndex++,
                        scene
                    ).apply {
                        parent = this@LineMarker
                    })
            }
        }

        signals.add(
            CSignal(
                signalTo.getPosition().x,
                signalTo.getPosition().y,
                CTypes.SIGNAL_RANGE_POINT,
                signalIndex,
                scene
            ).apply {
                parent = this@LineMarker
            })


       /* val wirePathRouter = WirePathRouter(connection, scene)
        wirePathRouter.route(signalFrom, signalTo).also { pathQueue ->
            var countPoint = linePointCountX + linePointCountY
            val startNode = pathQueue.removeFirst()
            val endNode = pathQueue.removeLast()
            var signalIndex = 0
            val directionX = sign(startNode.x - endNode.x)
            val directionY = sign(startNode.y - endNode.y)
            signals.add(
                CSignal(
                    startNode.x,
                    startNode.y,
                    CTypes.SIGNAL_RANGE_POINT,
                    signalIndex,
                    scene
                ).apply {
                    parent = this@LineMarker
                })

            signalIndex++
            while (countPoint > 0) {
                if (pathQueue.size == 1) {
                    val node = pathQueue[0]
                     signals.add(
                        CSignal(
                            node.x,
                            node.y,
                            CTypes.SIGNAL_RANGE_POINT,
                            signalIndex,
                            scene
                        ).apply {
                            parent = this@LineMarker
                        })
                } else {
                    val node = pathQueue.removeFirst()
                    val x =  node.x
                    val y =  node.y

                    signals.add(
                        CSignal(
                            x,
                            y,
                            CTypes.SIGNAL_RANGE_POINT,
                            signalIndex,
                            scene
                        ).apply {
                            parent = this@LineMarker
                        })
                }
                signalIndex++
                countPoint--
            }

            signals.add(
                CSignal(
                    endNode.x ,
                    endNode.y ,
                    CTypes.SIGNAL_RANGE_POINT,
                    signalIndex,
                    scene
                ).apply {
                    parent = this@LineMarker
                })

            /* enables user to access the wire nodes easily without moving the components they are connected to
            * this is because sometimes the nodes overlaps with the components. So we make sure the nodes are not
            * overlapping the components by moving in by a small offset just enough for the user to move the nodes independently*/
           for(i in 1 until signals.size - 2){
                val current = signals[i]
                val next = signals[i + 1]
                val prev = signals[i - 1]
                val offsetX = 60f
                val offsetY = 60f
                if(current.getPosition().x == next.getPosition().x &&
                    current.getPosition().y == next.getPosition().y &&
                    endNode.x == current.getPosition().x && endNode.y == current.getPosition().y){
                    val directionX = sign(prev.getPosition().x - current.getPosition().x)
                    val directionY = sign(prev.getPosition().y - current.getPosition().y)
                    val x = current.getPosition().x + offsetX * directionX
                    val y = current.getPosition().y + offsetY * directionY
                    current.updatePosition(x, y)
                }
            }
        }*/


        //initialize(scene)
        createMarker(scene)
        previousFromPosition.set(from.value.getPosition())
        previousToPosition.set(to.value.getPosition())
    }

    fun getNodeOriginFrom(node: ListNode): LineMarker {
        if (node.value !is CSignal) {
            return this
        } else {
            var parent = node.value as CSignal
            var origin = this
            while (parent.parent != null && parent.parent is LineMarker) {
                origin = (parent.parent as LineMarker)
                if (origin.from.value is CSignal) {
                    parent = origin.from.value as CSignal
                } else {
                    break
                }
            }
            return origin
        }
    }

    fun getNodeOriginDepth():Int{
        val node = from
        var depth = 0
        if (node.value !is CSignal) {
            return depth
        } else {
            var parent = node.value as CSignal
            var origin: Entity
            while (parent.parent != null && parent.parent is LineMarker) {
                origin = (parent.parent as LineMarker)
                if (origin.from.value is CSignal) {
                    parent = origin.from.value as CSignal
                } else {
                    break
                }
                depth++
            }
            return depth
        }
    }

    override fun detachSelf() {
        super.detachSelf()
        lines.forEach {
            it.detachSelf()
        }
        signals.forEach {
            it.detachSelf()
        }
        lineRect.forEach {
            it.detachSelf()
        }
        if(from.value is CSignal){
            from.value.isLineMarkerSource = false
        }
        if(to.value is CSignal){
            to.value.isLineMarkerSource = false
        }
    }

    // removes marker for the parent node
    fun removeSelf() {
        detachSelf()
        getNodeOriginFrom(from).from.removeMarker(this)
    }

    override fun attachSelf() {
        super.attachSelf()
        scene.getLayerById(LayerEnums.CONNECTION_LAYER.name).also { layer ->
            lines.forEach {
                it.isRemoved = false
                layer.attachChild(it)
            }
        }

        lineRect.onEach {
            it.isVisible = false
            it.isRemoved = false
            scene.getLayerById(LayerEnums.GATE_LAYER.name).also{ layer ->
                layer.attachChild(it)
            }
        }

        scene.getLayerById(LayerEnums.CONNECTION_LAYER_INPUTS.name).also { layer ->
            signals.forEach {
                it.isRemoved = false
                layer.attachChild(it)
            }
        }

        getNodeOriginFrom(from).also { marker ->
            marker.from.insertChildUnmarked(to, this,!marker.hasParentMarker)
        }
        if(from.value is CSignal){
            from.value.isLineMarkerSource = true
        }
        if(to.value is CSignal){
            to.value.isLineMarkerSource = true
        }
    }

    private fun createMarker(scene: PlayGroundScene) {
        scene.getLayerById(LayerEnums.CONNECTION_LAYER.name).also { layer ->
            for (i in 0 until signals.size - 1) {
                val prev = signals[i].getPosition()
                val next = signals[i + 1].getPosition()
                lines.add(
                    CLine(
                        prev.x,
                        prev.y,
                        next.x,
                        next.y,
                        CDefaults.lineWeight
                    ).also { line ->
                        layer.attachChild(line)
                    })
            }
        }
        val colorRect = Color(EnvironmentTheme.colorPrimary).apply {
            a = 0.5f
        }

        for (i in 0 until signals.size - 1){
            val a = signals[i]
            val b = signals[i + 1]
            val start = if(i + 1 != signals.size - 1) a else b
            val end =  if((i + 1) == signals.size - 1)  a else b
            lineRect.add(CRangeLine(  start, end,this,colorRect, scene).also {
                //it.isMovable = i != 0 && i != signals.size - 2
            })
        }
        lineRect.onEach {
            it.isVisible = false
            scene.getLayerById(LayerEnums.GATE_LAYER.name).also{ layer ->
                layer.attachChild(it)
            }
        }
        scene.getLayerById(LayerEnums.CONNECTION_LAYER_INPUTS.name).also { layer ->
            // to prevent collisions during touch don't attach the first and the last point
            for (i in 1 until signals.size - 1) {
                layer.attachChild(signals[i])
            }
        }

    }

    fun insertSplitNodeStartEnd(insertIndex:Int, fromIndex:Int): CSignal{
        val node = signals[fromIndex]
       return CSignal(node.getPosition().x, node.getPosition().y,
            CTypes.SIGNAL_RANGE_POINT,0, scene).also { signal->
                signal.parent = node.parent
            scene.getLayerById(LayerEnums.CONNECTION_LAYER_INPUTS.name).also { layer ->
                layer.attachChild(node)
            }
            scene.getLayerById(LayerEnums.CONNECTION_LAYER.name).also { layer ->
                CLine(
                    node.getPosition().x,
                    node.getPosition().y,
                    signal.getPosition().x,
                    signal.getPosition().y,
                    CDefaults.lineWeight
                ).also { line ->
                    layer.attachChild(line)
                    lines.add(line)
                }
            }
            signals.add(insertIndex, signal)
        }
    }

    fun insertSplitNodeMiddle(insertIndex:Int, fromIndex:Int): CSignal{
        val node = signals[fromIndex]
        return CSignal(node.getPosition().x, node.getPosition().y,
            CTypes.SIGNAL_RANGE_POINT,0, scene).also { signal->
            signal.parent = node.parent
            scene.getLayerById(LayerEnums.CONNECTION_LAYER_INPUTS.name).also { layer ->
                layer.attachChild(signal)
            }
            scene.getLayerById(LayerEnums.CONNECTION_LAYER.name).also { layer ->
                CLine(
                    node.getPosition().x,
                    node.getPosition().y,
                    signal.getPosition().x,
                    signal.getPosition().y,
                    CDefaults.lineWeight
                ).also { line ->
                    layer.attachChild(line)
                    lines.add(line)
                }

            }
            signals.add(insertIndex, signal)
        }
    }

    fun hardResetSignals(values: MutableList<Pair<CSignal, Vector2>>){
        signals.onEach {
            it.detachSelf()
        }
        lineRect.onEach {
            it.detachSelf()
        }
        lines.onEach {
            it.detachSelf()
        }
        signals.clear()
        lineRect.clear()
        lines.clear()
        values.onEach { value ->
            value.first.also { signal ->
                signal.updatePosition(value.second)
                signals.add(signal)
            }
        }
        scene.getLayerById(LayerEnums.CONNECTION_LAYER_INPUTS.name).also { layer ->
            signals.onEachIndexed {index, signal ->
                signal.isRemoved = false
                signal.signalIndex = index
                layer.attachChild(signal)
            }
        }
       createMarker(scene)
    }

    fun splitNode(startIndex: Int){
        val colorRect = Color(EnvironmentTheme.colorPrimary).apply {
            a = 0.5f
        }
        if(startIndex - 1 == 0){
           insertSplitNodeStartEnd(0 ,0)
           insertSplitNodeStartEnd(0,0)
            signals.onEachIndexed { index, signal ->
                signal.signalIndex = index
            }
        } else if( startIndex + 1 == signals.size - 1){
            insertSplitNodeStartEnd(signals.size, signals.size - 1)
            insertSplitNodeStartEnd(signals.size,signals.size - 1)
            signals.onEachIndexed { index, signal ->
                signal.signalIndex = index
            }
        }else{
            insertSplitNodeMiddle(startIndex + 1,startIndex)
            insertSplitNodeMiddle(startIndex + 1,startIndex)
            signals.onEachIndexed { index, signal ->
                signal.signalIndex = index
            }
        }

        linePointCountX = signals.size / 2
        linePointCountY = signals.size / 2

        lineRect.forEach {
            it.detachSelf()
        }
        lineRect.clear()
        for (i in 1 until signals.size - 2){
            lineRect.add(CRangeLine(signals[i], signals[i + 1],this,colorRect, scene))
        }
        scene.getLayerById(LayerEnums.GATE_LAYER.name).also { layer ->
            lineRect.onEach {
                it.isVisible = false
                layer.attachChild(it)
            }
        }

    }

    fun updateConnectorPositions(){
        val signalFrom = if(isSourceSignal()) from.value else from.value.signals[signalFrom]
        val signalTo =  if (isDestinationSignal()) to.value else to.value.signals[signalTo]
        val pFrom = signalFrom.getPosition()
        val pTo = signalTo.getPosition()
        // the first and last marker come from the origin node
        if (signals.isNotEmpty()) {
            signals[0].updatePosition(pFrom.x, pFrom.y)
            signals[signals.size - 1].updatePosition(pTo.x, pTo.y)
        }
    }

    override fun update() {
        val signalFrom = if(isSourceSignal()) from.value else from.value.signals[signalFrom]
        val signalTo =  if (isDestinationSignal()) to.value else to.value.signals[signalTo]
        val pFrom = signalFrom.getPosition()
        val pTo = signalTo.getPosition()
        var isRangeLineSelected = false
        // the first and last marker come from the origin node
        if (signals.isNotEmpty()) {
            signals[0].updatePosition(pFrom.x, pFrom.y)
            signals[signals.size - 1].updatePosition(pTo.x, pTo.y)
        }

        for (i in 0 until signals.size) {
            signals[i].update()
        }

        lineRect.onEach { rect->
            isRangeLineSelected = isRangeLineSelected || rect.isVisible
        }

        // autocorrects the line segments positions
        if(autoCorrectNodeEnabled) {
            val offsetXA =  from.value.getPosition().x - previousFromPosition.x
            val offsetYA =  from.value.getPosition().y - previousFromPosition.y
            val offsetXB = to.value.getPosition().x - previousToPosition.x
            val offsetYB = to.value.getPosition().y - previousToPosition.y
            for(i in 1 until signals.size - 1){
                signals[i].also {signal->
                    if(offsetXA != 0f || offsetYA != 0f) {
                        signal.updatePosition(
                            signal.getPosition().x + offsetXA,
                            signal.getPosition().y + offsetYA
                        )
                    }else{
                        signal.updatePosition(
                            signal.getPosition().x + offsetXB,
                            signal.getPosition().y + offsetYB
                        )
                    }
                }
            }

            // all points should be at a right angle from an origin point
            for(i in 1 until signals.size / 2){
                 val a  = signals[i - 1]
                 val b = signals[i]
                 val c = signals[i + 1]
                if(a.getPosition().x != b.getPosition().x && (!a.selected && !b.selected|| isRangeLineSelected)){
                    if(b.getPosition().y == c.getPosition().y){
                        b.updatePosition(a.getPosition().x,b.getPosition().y)
                    }else if(b.getPosition().x == c.getPosition().x){
                        b.updatePosition(b.getPosition().x,a.getPosition().y)
                    }
                }else if(a.getPosition().y != b.getPosition().y && (!a.selected && !b.selected|| isRangeLineSelected)){
                    if(b.getPosition().x == c.getPosition().x){
                        b.updatePosition(b.getPosition().x,a.getPosition().y)
                    }else if(b.getPosition().y == c.getPosition().y){
                        b.updatePosition(a.getPosition().x,b.getPosition().y)
                    }
                }
            }
            for(i in  signals.size - 1 downTo signals.size / 2 + 1){
                val a  = signals[i]
                val b = signals[i - 1]
                val c = signals[i - 2]
                if(a.getPosition().x != b.getPosition().x&&  (!a.selected && !b.selected|| isRangeLineSelected)){
                    if(b.getPosition().y == c.getPosition().y){
                        b.updatePosition(a.getPosition().x,b.getPosition().y)
                    }else if(b.getPosition().x == c.getPosition().x){
                        b.updatePosition(b.getPosition().x,a.getPosition().y)
                    }
                }else if(a.getPosition().y != b.getPosition().y&&  (!a.selected && !b.selected|| isRangeLineSelected)){
                    if(b.getPosition().x == c.getPosition().x){
                        b.updatePosition(b.getPosition().x,a.getPosition().y)
                    }else if(b.getPosition().y == c.getPosition().y){
                        b.updatePosition(a.getPosition().x,b.getPosition().y)
                    }
                }
            }
            for (i in 1 until signals.size - 1) {
                val a = signals[i - 1]
                val b = signals[i]
                if (a.getPosition().x != b.getPosition().x && a.getPosition().y != b.getPosition().y &&  (!a.selected && !b.selected|| isRangeLineSelected)) {
                    val distX = abs(b.getPosition().x - a.getPosition().x)
                    val distY = abs(b.getPosition().y - a.getPosition().y)
                    if (distX < distY) {
                        b.updatePosition(a.getPosition().x, b.getPosition().y)
                    } else {
                        b.updatePosition(b.getPosition().x, a.getPosition().y)
                    }
                }
            }

            for (i in signals.size - 1 downTo 2) {
                val a = signals[i]
                val b = signals[i - 1]
                if (a.getPosition().x != b.getPosition().x && a.getPosition().y != b.getPosition().y &&  (!a.selected && !b.selected|| isRangeLineSelected)) {
                    val distX = abs(b.getPosition().x - a.getPosition().x)
                    val distY = abs(b.getPosition().y - a.getPosition().y)
                    if (distX < distY) {
                        b.updatePosition(a.getPosition().x, b.getPosition().y)
                    } else {
                        b.updatePosition(b.getPosition().x, a.getPosition().y)
                    }
                }
            }

           /* for (i in 0 until signals.size) {
                signals[i].also { a ->
                    if (i + 2 < signals.size) {
                        val b = signals[i + 1]
                        val c = signals[i + 2]
                        if (a.getPosition().x == b.getPosition().x && a.getPosition().x == c.getPosition().x) {
                            if (b.getPosition().y > a.getPosition().y && b.getPosition().y > c.getPosition().y) {
                                b.updatePosition(b.getPosition().x, a.getPosition().y)
                            } else if (b.getPosition().y < c.getPosition().y && b.getPosition().y < a.getPosition().y) {
                                b.updatePosition(b.getPosition().x, c.getPosition().y)
                            }
                        } else if (a.getPosition().y == b.getPosition().y && a.getPosition().y == c.getPosition().y) {
                            if (b.getPosition().x > a.getPosition().x && b.getPosition().x > c.getPosition().x) {
                                b.updatePosition(a.getPosition().x, b.getPosition().y)
                            } else if (b.getPosition().x < c.getPosition().x && b.getPosition().x < a.getPosition().x) {
                                b.updatePosition(c.getPosition().x, b.getPosition().y)
                            }
                        }
                    }
                }
            }*/
            //TODO: prevent the points from complete obfuscation
        }

        previousFromPosition.set(from.value.getPosition())
        previousToPosition.set(to.value.getPosition())

        signals.forEach {
            it.snapAlignOriginPoints = false
        }

        from.value.snapAlignOriginPoints = false
        to.value.snapAlignOriginPoints = false

        // mark, highlight lines and set coordinates
        var origin:LineMarker
        var parentMarker:LineMarker
        var parentNodeMarker: CNode
        // in case it's a nested connection we highlight it based on the source origin node
        if(isSourceSignal()){
            parentMarker = getNodeOriginFrom(from)
            origin = ((from.value as CSignal).parent as LineMarker)
            parentNodeMarker = parentMarker.from.value.signals[parentMarker.signalFrom]
        }else{
            origin = this
            parentMarker = this
            parentNodeMarker = from.value.signals[this.signalFrom]
        }
        markerActive = false
        for (i in 0 until signals.size - 1) {
            val prevSignal = signals[i]
            val nextSignal = signals[i + 1]
            val prev = prevSignal.getPosition()
            val next = nextSignal.getPosition()
            lines[i].also { line ->
                val lineColorOn = if(colorSignalOnPallete == null) SIGNAL_ACTIVE_COLOR else colorSignalOnPallete!!.color
                val lineColorOff = if(colorSignalOffPallete == null) LINE_MARKER_INACTIVE else colorSignalOffPallete!!.color
                line.color = if (parentNodeMarker.value == CNode.SIGNAL_ACTIVE) lineColorOn else lineColorOff
                line.updatePosition(prev.x, prev.y, next.x, next.y)
            }
            markerActive = markerActive || nextSignal.selected || prevSignal.selected || origin.markerActive || parentMarker.markerActive
        }
        if (markerActive) {
            updateColor(LINE_MARKER_ACTIVE)
        }
        lineRect.onEach {
            it.update()
        }

        // efficient way to remove deleted pallete
        colorSignalOnPallete?.also {
            if(!it.isActive){
                colorSignalOnPallete = null
            }
        }
        colorSignalOffPallete?.also {
            if(!it.isActive){
                colorSignalOffPallete = null
            }
        }
    }

    fun areNodePositionEqual(a: CNode,b: CNode): Boolean{
        return a.getPosition().x == b.getPosition().x && a.getPosition().y == b.getPosition().y
    }

    fun isSourceSignal(): Boolean{
        return from.value is CSignal
    }
    fun isDestinationSignal():Boolean{
        return to.value is CSignal
    }
    override fun updateColor(color: Color) {
        lines.forEach {
            it.color = color
        }
    }

    override fun contains(x: Float, y: Float): CollectableEntity? {
        return null
    }

    override fun contains(entity: CNode): CollectableEntity? {
        for (i in 1 until signals.size - 1) {
            val obj = signals[i].contains(entity)
            if (obj != null) {
                return obj
            }
        }
        for(i in 0 until lineRect.size){
            val rect = lineRect[i]
            val obj = lineRect[i].contains(entity)
            if(obj != null){
                rect.setVisibility(true)
                return obj
            }
        }
        return null
    }

    override fun contains(rect: Rectangle): CollectableEntity? {
        for (i in 1 until signals.size - 1) {
            val obj = signals[i].contains(rect)
            if (obj != null) {
                return obj
            }
        }
        for(i in 0 until lineRect.size){
            val rect = lineRect[i]
            val obj = rect.contains(rect)
            if(obj != null){
                rect.setVisibility(true)
                return obj
            }
        }
        return null
    }

    fun clone(
        from: ListNode,
        to: ListNode,
        signalFrom: Int,
        signalTo: Int,
        scene: PlayGroundScene
    ): LineMarker {
        return LineMarker(
            scene,
            from,
            to,
            signalFrom,
            signalTo,
            index,
            linePointCountX,
            linePointCountY
        ).also {
            it.colorSignalOnPallete = colorSignalOnPallete
            it.colorSignalOffPallete = colorSignalOffPallete
            it.initialize(scene)
        }
    }

}
