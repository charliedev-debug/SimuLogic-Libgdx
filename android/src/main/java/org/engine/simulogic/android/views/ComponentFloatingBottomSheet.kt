package org.engine.simulogic.android.views

import android.app.Activity
import android.view.GestureDetector
import android.view.MotionEvent
import org.engine.simulogic.R
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import androidx.appcompat.widget.AppCompatImageButton
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.engine.simulogic.android.circuits.storage.UserSettings
import org.engine.simulogic.android.views.adapters.ComponentItem
import org.engine.simulogic.android.views.adapters.ComponentViewAdapter
import org.engine.simulogic.android.views.interfaces.IComponentAdapterListener


class ComponentFloatingBottomSheet(private val listener: IComponentAdapterListener? = null)  {
    companion object {
        const val AND_COMPONENT = "AND"
        const val OR_COMPONENT = "OR"
        const val XOR_COMPONENT = "XOR"
        const val NOR_COMPONENT = "NOR"
        const val NOT_COMPONENT = "NOT"
        const val NAND_COMPONENT = "NAND"
        const val XNOR_COMPONENT = "XNOR"
        const val CLOCK_COMPONENT_1HZ = "1Hz"
        const val CLOCK_COMPONENT_5HZ = "5Hz"
        const val CLOCK_COMPONENT_10HZ = "10Hz"
        const val CLOCK_COMPONENT_20HZ = "20Hz"
        const val CLOCK_COMPONENT_30HZ = "30Hz"
        const val CLOCK_COMPONENT_40HZ = "40Hz"
        const val CLOCK_COMPONENT_60HZ = "60Hz"
        const val CLOCK_COMPONENT_CUSTOM = "CUSTOM"
        const val D_LATCH_COMPONENT = "D-LATCH"
        const val SR_LATCH_COMPONENT = "SR-LATCH"
        const val D_FLIP_FLOP_COMPONENT = "D-FLIP-FLOP"
        const val JK_FLIP_FLOP_COMPONENT = "JK-FLIP-FLOP"
        const val T_FLIP_FLOP_COMPONENT = "T-FLIP-FLOP"
        const val AND_THREE_INPUT_COMPONENT = "AND-3"
        const val NAND_THREE_INPUT_COMPONENT = "NAND-3"
        const val OR_THREE_INPUT_COMPONENT = "OR-3"
        const val NOR_THREE_INPUT_COMPONENT = "NOR-3"
        const val POINT_COMPONENT = "POINT"
        const val LED_COMPONENT = "LED"
        const val POWER_ON_COMPONENT = "POWER ON"
        const val POWER_OFF_COMPONENT = "POWER OFF"
        const val PULSE_BUTTON_COMPONENT = "PULSE-BTN"
        const val RANDOM_COMPONENT = "RANDOM"
        const val TEXT_COMPONENT = "TEXT"
        const val SS_DISPLAY_COMPONENT = "SS-DISPLAY"
        const val CUSTOM_COMPONENT = "CUSTOM"
        const val BCD_DISPLAY_COMPONENT = "BCD-DISPLAY"
        const val DATA_BUS_COMPONENT = "DATA-BUS"
        const val DATA_BUS_FAN_OUT_COMPONENT = "FAN-OUT-BUS"
        const val CHANNEL_COMPONENT = "CHANNEL"
        const val FULL_ADDER_COMPONENT = "FULL-ADDER"
        const val  HALF_ADDER_COMPONENT = "HALF-ADDER"
        const val MULTIPLEXER_1_2_COMPONENT = "MUXER 1-2"
        const val DEMULTIPLEXER_2_1_COMPONENT = "DEMUXER 2-1"
        const val MULTIPLEXER_1_4_COMPONENT = "MUXER 1-4"
        const val DEMULTIPLEXER_4_1_COMPONENT = "DEMUXER 4-1"
        const val MULTIPLEXER_1_8_COMPONENT = "MUXER 1-8"
        const val DEMULTIPLEXER_8_1_COMPONENT = "DEMUXER 8-1"
        const val MULTIPLEXER_1_16_COMPONENT = "MUXER 1-16"
        const val DEMULTIPLEXER_16_1_COMPONENT = "DEMUXER 16-1"
        const val DECODER_2_4_COMPONENT = "DECODE 2-4"
        const val DECODER_3_8_COMPONENT = "DECODE 3-8"
        const val DECODER_4_16_COMPONENT = "DECODE 4-16"
        const val ENCODER_4_2_COMPONENT = "ENCODE 4-2"
        const val ENCODER_8_3_COMPONENT = "ENCODE 8-3"
        const val ENCODER_16_4_COMPONENT = "ENCODE 16-4"
        const val IMPORT_INTEGRATED_CIRCUIT = "IMPORT IC"
        const val INTEGRATED_CIRCUIT_INPUT_TOP = "IC IN TOP"
        const val INTEGRATED_CIRCUIT_INPUT_BOTTOM = "IC IN BOTTOM"
        const val INTEGRATED_CIRCUIT_INPUT_RIGHT = "IC IN RIGHT"
        const val INTEGRATED_CIRCUIT_INPUT_LEFT = "IC IN LEFT"
        const val INTEGRATED_CIRCUIT_OUTPUT_TOP = "IC OUT TOP"
        const val INTEGRATED_CIRCUIT_OUTPUT_BOTTOM = "IC OUT BOTTOM"
        const val INTEGRATED_CIRCUIT_OUTPUT_RIGHT = "IC OUT RIGHT"
        const val INTEGRATED_CIRCUIT_OUTPUT_LEFT = "IC OUT LEFT"
    }
    private var isPremiumUser = false
    private val userSettings = UserSettings()
    private lateinit var slideOutAnim: Animation
    private lateinit var slideInAnim: Animation
    private lateinit var mainView: View
    var onDismissListener: OnDismissListener? = null
     fun initViews(context: Activity) {
        runBlocking {
            isPremiumUser = userSettings.getDataBoolean(context, UserSettings.PREMIUM_USER,false).first()
        }
        val parentView = context.findViewById<View>(android.R.id.content)
            mainView  = parentView.findViewById(R.id.bottom_sheet_view)
        val gatesRecyclerview = mainView.findViewById<RecyclerView>(R.id.gates_component_list)
        val spaceOptimizationRecyclerview = mainView.findViewById<RecyclerView>(R.id.space_optimization_component_list)
        val clockRecyclerview = mainView.findViewById<RecyclerView>(R.id.clock_component_list)
        val displayRecyclerview = mainView.findViewById<RecyclerView>(R.id.display_component_list)
        val memoryRecyclerview = mainView.findViewById<RecyclerView>(R.id.memory_component_list)
        val generalRecyclerview = mainView.findViewById<RecyclerView>(R.id.general_component_list)
        val templateRecyclerview = mainView.findViewById<RecyclerView>(R.id.template_component_list)
        val arithmeticUnitsRecyclerview = mainView.findViewById<RecyclerView>(R.id.arithmetic_units_component_list)
        val combinationalUnitsRecyclerview = mainView.findViewById<RecyclerView>(R.id.combinational_units_component_list)
        val dismissButton = mainView.findViewById<AppCompatImageButton>(R.id.dismiss_sheet)
            slideOutAnim = AnimationUtils.loadAnimation(context, R.anim.slide_out)
            slideInAnim = AnimationUtils.loadAnimation(context, R.anim.slide_in)
        val spanCount = 4
        val spacing = 5
        val includeEdge = false
         gatesRecyclerview.layoutManager = GridLayoutManager(context,spanCount)
         clockRecyclerview.layoutManager = GridLayoutManager(context,spanCount)
         memoryRecyclerview.layoutManager = GridLayoutManager(context, 3)
         generalRecyclerview.layoutManager = GridLayoutManager(context,spanCount)
         templateRecyclerview.layoutManager = GridLayoutManager(context,spanCount)
         arithmeticUnitsRecyclerview.layoutManager = GridLayoutManager(context, 2)
         displayRecyclerview.layoutManager = GridLayoutManager(context,3)
         spaceOptimizationRecyclerview.layoutManager = GridLayoutManager(context, 3)
         combinationalUnitsRecyclerview.layoutManager = GridLayoutManager(context,5)
        val gatesAdapter = ComponentViewAdapter()
        gatesAdapter.insert(AND_COMPONENT, R.drawable.gate_and)
        gatesAdapter.insert(OR_COMPONENT, R.drawable.gate_or)
        gatesAdapter.insert(XOR_COMPONENT, R.drawable.gate_xor)
        gatesAdapter.insert(NOR_COMPONENT, R.drawable.gate_nor)
        gatesAdapter.insert(NOT_COMPONENT, R.drawable.gate_not)
        gatesAdapter.insert(NAND_COMPONENT, R.drawable.gate_nand)
        gatesAdapter.insert(XNOR_COMPONENT, R.drawable.gate_xnor)
        gatesAdapter.showPremiumIndicator = !isPremiumUser
        val spaceOptimizationAdapter = ComponentViewAdapter()
        spaceOptimizationAdapter.insert(AND_THREE_INPUT_COMPONENT, R.drawable.and_three_input,isPremium = true)
        spaceOptimizationAdapter.insert(NAND_THREE_INPUT_COMPONENT, R.drawable.nand_three_input,isPremium = true)
        spaceOptimizationAdapter.insert(OR_THREE_INPUT_COMPONENT, R.drawable.or_three_input,isPremium = true)
        spaceOptimizationAdapter.insert(NOR_THREE_INPUT_COMPONENT, R.drawable.nor_three_input,isPremium = true)
        spaceOptimizationAdapter.insert(POINT_COMPONENT, R.drawable.point_component, isPremium = true)
        spaceOptimizationAdapter.showPremiumIndicator = !isPremiumUser
        val clockAdapter = ComponentViewAdapter()
        clockAdapter.insert(CLOCK_COMPONENT_1HZ, R.drawable.clock_1hz)
        clockAdapter.insert(CLOCK_COMPONENT_5HZ, R.drawable.clock_5hz)
        clockAdapter.insert(CLOCK_COMPONENT_10HZ, R.drawable.clock_10hz)
        clockAdapter.insert(CLOCK_COMPONENT_20HZ, R.drawable.clock_20hz)
        clockAdapter.insert(CLOCK_COMPONENT_30HZ, R.drawable.clock_30hz)
        clockAdapter.insert(CLOCK_COMPONENT_40HZ, R.drawable.clock_40hz)
        clockAdapter.insert(CLOCK_COMPONENT_60HZ, R.drawable.clock_60hz)
        clockAdapter.insert(CLOCK_COMPONENT_CUSTOM, R.drawable.clock_custom)
        clockAdapter.showPremiumIndicator = !isPremiumUser
        val displayAdapter = ComponentViewAdapter()
        displayAdapter.insert(LED_COMPONENT, R.drawable.component_led)
        displayAdapter.insert(SS_DISPLAY_COMPONENT, R.drawable.ss_display)
        displayAdapter.insert(BCD_DISPLAY_COMPONENT, R.drawable.bcd_display)
        displayAdapter.showPremiumIndicator = !isPremiumUser
        val memoryAdapter = ComponentViewAdapter()
        memoryAdapter.insert(D_LATCH_COMPONENT, R.drawable.d_latch)
        memoryAdapter.insert(SR_LATCH_COMPONENT, R.drawable.sr_latch,isPremium = true)
        memoryAdapter.insert(D_FLIP_FLOP_COMPONENT, R.drawable.d_flip_flop)
        memoryAdapter.insert(T_FLIP_FLOP_COMPONENT, R.drawable.t_flip_flop,isPremium = true)
        memoryAdapter.showPremiumIndicator = !isPremiumUser
        memoryAdapter.insert(JK_FLIP_FLOP_COMPONENT, R.drawable.jk_flip_flop, isPremium = true)
        val generalAdapter = ComponentViewAdapter()
        generalAdapter.insert(POWER_ON_COMPONENT, R.drawable.power_on)
        generalAdapter.insert(POWER_OFF_COMPONENT, R.drawable.power_off)
        generalAdapter.insert(PULSE_BUTTON_COMPONENT, R.drawable.pulse_button_off,isPremium = true)
        generalAdapter.insert(RANDOM_COMPONENT, R.drawable.random)
        generalAdapter.insert(TEXT_COMPONENT, R.drawable.text)
         generalAdapter.insert(DATA_BUS_COMPONENT, R.drawable.data_bus)
        //  generalAdapter.insert(DATA_BUS_FAN_OUT_COMPONENT, R.drawable.data_bus)
        generalAdapter.insert(CHANNEL_COMPONENT, R.drawable.channel)
        generalAdapter.showPremiumIndicator = !isPremiumUser
        val templateAdapter = ComponentViewAdapter()
        templateAdapter.insert(IMPORT_INTEGRATED_CIRCUIT, R.drawable.ic_import)
        templateAdapter.insert(INTEGRATED_CIRCUIT_INPUT_TOP, R.drawable.ic_i_top)
        templateAdapter.insert(INTEGRATED_CIRCUIT_INPUT_BOTTOM, R.drawable.ic_i_btm)
        templateAdapter.insert(INTEGRATED_CIRCUIT_INPUT_RIGHT, R.drawable.ic_i_rgt)
        templateAdapter.insert(INTEGRATED_CIRCUIT_INPUT_LEFT, R.drawable.ic_i_lft)
        templateAdapter.insert(INTEGRATED_CIRCUIT_OUTPUT_TOP, R.drawable.ic_o_top)
        templateAdapter.insert(INTEGRATED_CIRCUIT_OUTPUT_BOTTOM, R.drawable.ic_o_btm)
        templateAdapter.insert(INTEGRATED_CIRCUIT_OUTPUT_RIGHT, R.drawable.ic_o_rgt)
        templateAdapter.insert(INTEGRATED_CIRCUIT_OUTPUT_LEFT, R.drawable.ic_o_lft)
        templateAdapter.showPremiumIndicator = !isPremiumUser
        val arithmeticUnitAdapter = ComponentViewAdapter()
        arithmeticUnitAdapter.insert(FULL_ADDER_COMPONENT,R.drawable.full_adder,isPremium = true)
        arithmeticUnitAdapter.insert(HALF_ADDER_COMPONENT,R.drawable.half_adder,isPremium = true)
        arithmeticUnitAdapter.showPremiumIndicator = !isPremiumUser
        val combinationalUnitAdapter = ComponentViewAdapter()
        combinationalUnitAdapter.insert(MULTIPLEXER_1_2_COMPONENT,R.drawable.mulitplexer_1_2, isPremium = true)
        combinationalUnitAdapter.insert(MULTIPLEXER_1_4_COMPONENT,R.drawable.mulitplexer_1_4, isPremium = true)
        combinationalUnitAdapter.insert(MULTIPLEXER_1_8_COMPONENT,R.drawable.mulitplexer_1_8, isPremium = true)
        combinationalUnitAdapter.insert(MULTIPLEXER_1_16_COMPONENT,R.drawable.mulitplexer_1_16, isPremium = true)
        combinationalUnitAdapter.insert(DEMULTIPLEXER_2_1_COMPONENT,R.drawable.demultiplexer_2_1, isPremium = true)
        combinationalUnitAdapter.insert(DEMULTIPLEXER_4_1_COMPONENT,R.drawable.demultiplexer_4_1, isPremium = true)
        combinationalUnitAdapter.insert(DEMULTIPLEXER_8_1_COMPONENT,R.drawable.demultiplexer_8_1, isPremium = true)
        combinationalUnitAdapter.insert(DEMULTIPLEXER_16_1_COMPONENT,R.drawable.demultiplexer_16_1, isPremium = true)

        combinationalUnitAdapter.insert(ENCODER_4_2_COMPONENT,R.drawable.encoder_3_2, isPremium = true)
        combinationalUnitAdapter.insert(ENCODER_8_3_COMPONENT,R.drawable.encoder_8_3, isPremium = true)
        combinationalUnitAdapter.insert(ENCODER_16_4_COMPONENT,R.drawable.encoder_16_4, isPremium = true)
        combinationalUnitAdapter.insert(DECODER_2_4_COMPONENT,R.drawable.decoder_2_3, isPremium = true)
        combinationalUnitAdapter.insert(DECODER_3_8_COMPONENT,R.drawable.decoder_3_8, isPremium = true)
        combinationalUnitAdapter.insert(DECODER_4_16_COMPONENT,R.drawable.decoder_4_16, isPremium = true)
        combinationalUnitAdapter.showPremiumIndicator = !isPremiumUser
         slideOutAnim.setAnimationListener(object : Animation.AnimationListener {
             override fun onAnimationStart(animation: Animation?) {
                 mainView.visibility = View.VISIBLE
             }
             override fun onAnimationEnd(animation: Animation?) {
                 mainView.clearAnimation()
                 mainView.visibility = View.GONE
                 onDismissListener?.dismiss()
             }
             override fun onAnimationRepeat(animation: Animation?) {}
         })

         slideInAnim.setAnimationListener(object : Animation.AnimationListener {
             override fun onAnimationStart(animation: Animation?) {
                 mainView.visibility = View.VISIBLE
             }
             override fun onAnimationEnd(animation: Animation?) {
                 mainView.clearAnimation()
                 mainView.visibility = View.VISIBLE
             }
             override fun onAnimationRepeat(animation: Animation?) {}
         })

        dismissButton.setOnClickListener {
            mainView.startAnimation(slideOutAnim)
        }

        // dismisses the dialog once a component item has been clicked
        val onDismissListener = object :IComponentAdapterListener{
            override fun onClickComponent(item: ComponentItem) {
               // dismiss()
            }
        }
        listener?.also {
            gatesAdapter.addListener(listener)
            gatesAdapter.addListener(onDismissListener)
        }
        listener?.also {
            spaceOptimizationAdapter.addListener(listener)
            spaceOptimizationAdapter.addListener(onDismissListener)
        }
        listener?.also {
            generalAdapter.addListener(listener)
            generalAdapter.addListener(onDismissListener)
        }
        listener?.also {
            clockAdapter.addListener(listener)
            clockAdapter.addListener(onDismissListener)
        }
        listener?.also {
            memoryAdapter.addListener(listener)
            memoryAdapter.addListener(onDismissListener)
        }
        listener?.also {
            displayAdapter.addListener(listener)
            displayAdapter.addListener(onDismissListener)
        }
        listener?.also {
            templateAdapter.addListener(listener)
            templateAdapter.addListener(onDismissListener)
        }
        listener?.also {
            arithmeticUnitAdapter.addListener(listener)
            arithmeticUnitAdapter.addListener(onDismissListener)
        }
        listener?.also {
            combinationalUnitAdapter.addListener(listener)
            combinationalUnitAdapter.addListener(onDismissListener)
        }

        /*generalRecyclerview.addItemDecoration(GridSpacingItemDecoration(spanCount, spacing, includeEdge))
        clockRecyclerview.addItemDecoration(GridSpacingItemDecoration(spanCount,spacing, includeEdge))
        gatesRecyclerview.addItemDecoration(GridSpacingItemDecoration(spanCount, spacing, includeEdge))
        templateRecyclerview.addItemDecoration(GridSpacingItemDecoration(spanCount,spacing, includeEdge))
        memoryRecyclerview.addItemDecoration(GridSpacingItemDecoration(spanCount, spacing, includeEdge))
        displayRecyclerview.addItemDecoration(GridSpacingItemDecoration(3, spacing, includeEdge))
        spaceOptimizationRecyclerview.addItemDecoration(GridSpacingItemDecoration(spanCount, spacing, includeEdge))
        arithmeticUnitsRecyclerview.addItemDecoration(GridSpacingItemDecoration(2,spacing,includeEdge))
        combinationalUnitsRecyclerview.addItemDecoration(GridSpacingItemDecoration(spanCount,spacing,includeEdge))*/
        generalRecyclerview.adapter = generalAdapter
        clockRecyclerview.adapter = clockAdapter
        gatesRecyclerview.adapter = gatesAdapter
        memoryRecyclerview.adapter = memoryAdapter
        templateRecyclerview.adapter = templateAdapter
        displayRecyclerview.adapter = displayAdapter
        arithmeticUnitsRecyclerview.adapter = arithmeticUnitAdapter
        spaceOptimizationRecyclerview.adapter = spaceOptimizationAdapter
        combinationalUnitsRecyclerview.adapter = combinationalUnitAdapter

         GestureDetector(context, object : GestureDetector.OnGestureListener{
             override fun onDown(p0: MotionEvent): Boolean {
                 return true
             }

             override fun onFling(
                 p0: MotionEvent?,
                 p1: MotionEvent,
                 x: Float,
                 y: Float
             ): Boolean {
                 return true
             }
             override fun onLongPress(p0: MotionEvent) {}
             override fun onScroll(
                 p0: MotionEvent?,
                 p1: MotionEvent,
                 x: Float,
                 y: Float
             ): Boolean {
                 if(y  <= -5f) {
                     mainView.startAnimation(slideOutAnim)
                 }
                 return true
             }
             override fun onShowPress(p0: MotionEvent) {}
             override fun onSingleTapUp(p0: MotionEvent): Boolean {
                 return true
             }

         }).also { gestureDetector ->
             mainView.setOnTouchListener { _, event -> gestureDetector.onTouchEvent(event) }
         }
    }

    fun show(){
        mainView.startAnimation(slideInAnim)
    }

    interface OnDismissListener{
        fun dismiss()
    }
}
