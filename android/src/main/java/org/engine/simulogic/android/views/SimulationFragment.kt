package org.engine.simulogic.android.views

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.engine.simulogic.android.PremiumPurchaseActivity
import org.engine.simulogic.android.SimulationActivity
import org.engine.simulogic.android.SimulationLoop
import org.engine.simulogic.android.circuits.components.CDefaults
import org.engine.simulogic.android.circuits.components.CNode
import org.engine.simulogic.android.circuits.components.ics.CCircuitIO
import org.engine.simulogic.android.circuits.components.other.Pallete
import org.engine.simulogic.android.circuits.storage.ProjectOptions
import org.engine.simulogic.android.circuits.storage.UserSettings
import org.engine.simulogic.android.events.MotionGestureListener
import org.engine.simulogic.android.helpers.ErrorLogs
import org.engine.simulogic.android.options.SimulationOptions
import org.engine.simulogic.android.ui.adapters.RecentAdapter
import org.engine.simulogic.android.ui.models.RecentItem
import org.engine.simulogic.android.utilities.ReviewHelper
import org.engine.simulogic.android.views.dialogs.AutoSaveDialog
import org.engine.simulogic.android.views.dialogs.ChannelDialog
import org.engine.simulogic.android.views.dialogs.CustomBroadCastBusDialog
import org.engine.simulogic.android.views.dialogs.CustomClockDialog
import org.engine.simulogic.android.views.dialogs.CustomColorPickerDialog
import org.engine.simulogic.android.views.dialogs.CustomDataBusDialog
import org.engine.simulogic.android.views.dialogs.ImportAsDialog
import org.engine.simulogic.android.views.dialogs.InfoDialog
import org.engine.simulogic.android.views.dialogs.LabelAnchorDialog
import org.engine.simulogic.android.views.dialogs.LabelDialog
import org.engine.simulogic.android.views.dialogs.LoadingDialog
import org.engine.simulogic.android.views.dialogs.LogErrorDialog
import org.engine.simulogic.android.views.dialogs.ProjectListDialog
import org.engine.simulogic.android.views.interfaces.IDialogLabelAnchorListener
import org.engine.simulogic.android.views.interfaces.IDialogLabelListener
import org.engine.simulogic.android.views.interfaces.ISimulationListener
import org.engine.simulogic.android.views.models.BottomSheetViewModel
import org.engine.simulogic.android.views.models.MenuViewModel
import java.io.File

class SimulationFragment : AndroidFragmentApplication() {
    private lateinit var projectOptions: ProjectOptions
    private lateinit var simulationOptions: SimulationOptions
    private val menuViewModel: MenuViewModel by activityViewModels()
    private val bottomSheetViewModel: BottomSheetViewModel by activityViewModels()
    private val userSettings = UserSettings()
    lateinit var simulationLoop: SimulationLoop

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val configuration = AndroidApplicationConfiguration()
        configuration.useImmersiveMode = false // Recommended, but not required.
        configuration.useGL30 = true
        projectOptions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getSerializable("projectOptions", ProjectOptions::class.java)!!
        }else{
            arguments?.getSerializable("projectOptions") as ProjectOptions
        }
        simulationOptions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getSerializable("simulationOptions", SimulationOptions::class.java)!!
        }else{
            arguments?.getSerializable("simulationOptions") as SimulationOptions
        }
        var isPremiumUser = true
        runBlocking {
            isPremiumUser = userSettings.getDataBoolean(requireContext(), UserSettings.PREMIUM_USER,false).first()
        }

        val loadingDialog = LoadingDialog(requireContext(), "Loading...",
                object : LoadingDialog.IDialogLoadingListener {
                    override fun onLoad() {
                        ErrorLogs.reset()
                        simulationLoop.componentManager.loadProject()
                    }
                    override fun onCancelled() {
                        Gdx.app.exit()
                        requireActivity().finish()
                    }

                    override fun onFinished() {
                        simulationLoop.isReady = true
                        if(ErrorLogs.isNotEmpty()){
                            LogErrorDialog(requireContext(), ErrorLogs.last()).show()
                        }
                    }
                })

        loadingDialog.show()

        simulationLoop = SimulationLoop(projectOptions, simulationOptions, object : ISimulationListener {
            override fun onPrepare() {}
                override fun onCreate() {
                    runOnUiThread {
                        // load data
                        loadingDialog.executeLoadRoutine()
                    }
                }
            })

        menuViewModel.message.observe(viewLifecycleOwner) { item ->
            if(item.isPremium && !isPremiumUser){
                // open payment activity
                Intent(this.activity, PremiumPurchaseActivity::class.java).also{ intent->
                    startActivity(intent)
                }
                return@observe
            }
            if (simulationLoop.isReady) {
                when (item.id) {
                    "Origin" -> {
                        simulationLoop.gestureListener.origin()
                    }

                    "Touch" -> {
                        simulationLoop.componentManager.setMode(MotionGestureListener.TOUCH_MODE)
                    }

                    "Interact" -> {
                        simulationLoop.componentManager.setMode(MotionGestureListener.INTERACT_MODE)
                    }

                    "Sel-Touch" -> {
                        simulationLoop.componentManager.setMode(MotionGestureListener.SELECTION_MODE)
                    }

                    "Sel-Range" -> {
                        simulationLoop.componentManager.setMode(MotionGestureListener.RANGED_SELECTION_MODE)
                    }

                    "Connect2" -> {
                        CDefaults.setLinePointCount(1, 1)
                        simulationLoop.componentManager.setMode(MotionGestureListener.CONNECTION_MODE)
                    }

                    "Connect4" -> {
                        CDefaults.setLinePointCount(2, 2)
                        simulationLoop.componentManager.setMode(MotionGestureListener.CONNECTION_MODE)
                    }

                    "Connect6" -> {
                        CDefaults.setLinePointCount(3, 3)
                        simulationLoop.componentManager.setMode(MotionGestureListener.CONNECTION_MODE)
                    }

                    "WireColor"->{
                        CustomColorPickerDialog(simulationLoop.connection,simulationLoop.componentManager.isLineMarkerSelected(),requireContext(),object :
                            CustomColorPickerDialog.ColorPickerDialogListener{
                            override fun apply(
                                colorPalleteOn: Pallete?,
                                colorPalleteOff: Pallete?
                            ) {
                                simulationLoop.componentManager.setLineColor(colorPalleteOn,colorPalleteOff)
                            }
                            }).show()
                    }

                    "Split-Node"->{
                        if(simulationLoop.componentManager.isSplitConnectionValid()) {
                            simulationLoop.componentManager.splitConnectionNode()
                        }else{
                            InfoDialog(requireContext(),"You must select a wire node to split!", "Invalid").show()
                        }
                    }

                    "Rotate" -> {
                        simulationLoop.componentManager.rotateRight()
                    }

                    "EditClock"->{
                        if(simulationLoop.componentManager.isCClockEditValid()){
                            CustomClockDialog(requireContext(),object : CustomClockDialog.OnEditProjectClickListener{
                                override fun success(freq: Float) {
                                    simulationLoop.componentManager.editCClock(freq)
                                }

                                override fun failure(msg: String) {

                                }

                                override fun cancel() {

                                }

                            }).show()
                        }else{
                            InfoDialog(requireContext(),"You must select a Clock to edit!", "Invalid").show()
                        }

                    }

                    "EditText"->{
                        if(simulationLoop.componentManager.isCLabelEditValid()) {
                            LabelDialog(requireContext(), object : IDialogLabelListener {
                                override fun onCompleted(text: String, fontSize: Int) {
                                    simulationLoop.componentManager.editCLabel(text, fontSize)
                                }

                                override fun onCancelled() {

                                }

                            }, "Edit Label").show()
                        }else{
                            InfoDialog(requireContext(),"You must select a text to edit!", "Invalid").show()
                        }
                    }

                    "A-Label"->{
                        if(simulationLoop.componentManager.isCAnchorLabelValid()) {
                            LabelAnchorDialog(
                                requireContext(),
                                object : IDialogLabelAnchorListener {
                                    override fun onCompleted(
                                        text: String,
                                        fontSize: Int,
                                        alignment: Int
                                    ) {
                                        simulationLoop.componentManager.insertCAnchorLabel(
                                            text,
                                            fontSize,
                                            alignment
                                        )
                                    }

                                    override fun onCancelled() {

                                    }

                                }).show()
                        }else{
                            InfoDialog(requireContext(),"You must select a component!", "Invalid").show()
                        }
                    }

                    "Group" ->{
                        simulationLoop.componentManager.insertGroup()
                    }

                    "UnGroup" ->{
                        simulationLoop.componentManager.removeGroup()
                    }

                    "CreateIC"->{
                        if(simulationLoop.componentManager.isIntegratedCircuitValid()){
                            simulationLoop.componentManager.loadIntegratedCircuit()
                        }else{
                            InfoDialog(requireContext(),"Invalid operation no input & output IC component detected!", "Invalid").show()
                        }
                    }

                    "UnmaskIC"->{
                        simulationLoop.componentManager.unMaskIntegratedCircuit()
                    }

                    "Redo" -> {
                        simulationLoop.componentManager.redo()
                    }

                    "Undo" -> {
                        simulationLoop.componentManager.undo()
                    }

                    "Cut" -> {
                        simulationLoop.componentManager.cut()
                    }

                    "Paste" -> {
                        simulationLoop.componentManager.paste()
                    }

                    "Copy" -> {
                        simulationLoop.componentManager.copy()
                    }

                    "Delete" -> {
                        simulationLoop.componentManager.delete()
                    }

                    "Save" -> {
                        AutoSaveDialog(
                            requireContext(),
                            "SAVING DATA",
                            object : AutoSaveDialog.IDialogLoadingListener {
                                override fun onCancelled() {
                                    //unused
                                }
                            }).show()
                        ReviewHelper.seedReviewFlow()
                        //  simulationLoop.componentManager.saveProject()
                    }
                }
            }
        }

        bottomSheetViewModel.message.observe(viewLifecycleOwner) { item ->

            if(item.isPremium && !isPremiumUser){
                // open payment activity
                Intent(this.activity, PremiumPurchaseActivity::class.java).also{ intent->
                    startActivity(intent)
                }
                return@observe
            }
            ReviewHelper.seedReviewFlow()
            // reset it to touch mode automatically
            simulationLoop.componentManager.setMode(MotionGestureListener.TOUCH_MODE)
            when (item.title) {
                ComponentBottomSheet.AND_COMPONENT -> {
                    simulationLoop.componentManager.insertAND()
                }

                ComponentBottomSheet.OR_COMPONENT -> {
                    simulationLoop.componentManager.insertOR()
                }

                ComponentBottomSheet.NAND_COMPONENT -> {
                    simulationLoop.componentManager.insertNAND()
                }

                ComponentBottomSheet.XOR_COMPONENT -> {
                    simulationLoop.componentManager.insertXOR()
                }

                ComponentBottomSheet.XNOR_COMPONENT -> {
                    simulationLoop.componentManager.insertXNOR()
                }

                ComponentBottomSheet.NOR_COMPONENT -> {
                    simulationLoop.componentManager.insertNOR()
                }

                ComponentBottomSheet.NOT_COMPONENT -> {
                    simulationLoop.componentManager.insertNOT()
                }

                ComponentBottomSheet.AND_THREE_INPUT_COMPONENT->{
                    simulationLoop.componentManager.insertANDThreeInput()
                }

                ComponentBottomSheet.NAND_THREE_INPUT_COMPONENT->{
                    simulationLoop.componentManager.insertNandThreeInput()
                }

                ComponentBottomSheet.OR_THREE_INPUT_COMPONENT->{
                    simulationLoop.componentManager.insertOrThreeInput()
                }

                ComponentBottomSheet.NOR_THREE_INPUT_COMPONENT->{
                    simulationLoop.componentManager.insertNorThreeInput()
                }

                ComponentBottomSheet.CLOCK_COMPONENT_1HZ -> {
                    simulationLoop.componentManager.insertCClock(1f)
                }

                ComponentBottomSheet.CLOCK_COMPONENT_5HZ -> {
                    simulationLoop.componentManager.insertCClock(1f / 5f)
                }

                ComponentBottomSheet.CLOCK_COMPONENT_10HZ -> {
                    simulationLoop.componentManager.insertCClock(1f / 10f)
                }

                ComponentBottomSheet.CLOCK_COMPONENT_20HZ -> {
                    simulationLoop.componentManager.insertCClock(1f / 20f)
                }

                ComponentBottomSheet.CLOCK_COMPONENT_30HZ -> {
                    simulationLoop.componentManager.insertCClock(1f / 30f)
                }

                ComponentBottomSheet.CLOCK_COMPONENT_40HZ -> {
                    simulationLoop.componentManager.insertCClock(1f / 40f)
                }

                ComponentBottomSheet.CLOCK_COMPONENT_60HZ -> {
                    simulationLoop.componentManager.insertCClock(1f / 60f)
                }

                ComponentBottomSheet.CLOCK_COMPONENT_CUSTOM -> {
                    CustomClockDialog(
                        requireContext(),
                        object : CustomClockDialog.OnEditProjectClickListener {
                            override fun success(freq: Float) {
                                simulationLoop.componentManager.insertCClock(freq)
                            }

                            override fun failure(msg: String) {
                                //unused
                            }

                            override fun cancel() {
                                //ignore
                            }

                        }).show()

                }

                ComponentBottomSheet.D_LATCH_COMPONENT -> {
                    simulationLoop.componentManager.insertCLatch()
                }

                ComponentBottomSheet.D_FLIP_FLOP_COMPONENT -> {
                    simulationLoop.componentManager.insertCDFlipFlop()
                }

                ComponentBottomSheet.SR_LATCH_COMPONENT -> {
                    simulationLoop.componentManager.insertCSRLatch()
                }

                ComponentBottomSheet.JK_FLIP_FLOP_COMPONENT -> {
                    simulationLoop.componentManager.insertCJKFlipFlop()
                }

                ComponentBottomSheet.T_FLIP_FLOP_COMPONENT -> {
                    simulationLoop.componentManager.insertCTFlipFlop()
                }

                ComponentBottomSheet.POINT_COMPONENT -> {
                    simulationLoop.componentManager.insertPoint()
                }

                ComponentBottomSheet.LED_COMPONENT -> {
                    simulationLoop.componentManager.insertCLed()
                }

                ComponentBottomSheet.POWER_ON_COMPONENT -> {
                    simulationLoop.componentManager.insertCPower(CNode.SIGNAL_ACTIVE)
                }

                ComponentBottomSheet.POWER_OFF_COMPONENT -> {
                    simulationLoop.componentManager.insertCPower(CNode.SIGNAL_INACTIVE)
                }

                ComponentBottomSheet.PULSE_BUTTON_COMPONENT ->{
                    simulationLoop.componentManager.insertPulseButton()
                }

                ComponentBottomSheet.RANDOM_COMPONENT -> {
                    simulationLoop.componentManager.insertCRandom()
                }

                ComponentBottomSheet.DATA_BUS_COMPONENT ->{
                    CustomDataBusDialog(requireContext(),object:CustomDataBusDialog.OnEditProjectClickListener{
                        override fun success(size: Int) {
                            simulationLoop.componentManager.insertCDataBus(size)
                        }
                        override fun failure(msg: String) {}
                        override fun cancel() {}
                    }).show()
                }

                ComponentBottomSheet.DATA_BUS_FAN_OUT_COMPONENT ->{
                    CustomBroadCastBusDialog(requireContext(),object :CustomBroadCastBusDialog.OnCreateBusListener{
                        override fun success(inputs: Int, segments: Int) {
                            simulationLoop.componentManager.insertCFanOutBus(inputs,segments)
                        }

                        override fun failure(msg: String) {

                        }

                        override fun cancel() {

                        }

                    }).show()
                }

                ComponentBottomSheet.CHANNEL_COMPONENT ->{
                    ChannelDialog(requireContext(), object :ChannelDialog.OnChannelListener{
                        override fun success(id: String, type: Int) {
                            simulationLoop.componentManager.insertChannel(id, type)
                        }

                        override fun failure(msg: String) {

                        }

                        override fun cancel() {

                        }

                    }).show()
                }

                ComponentBottomSheet.SS_DISPLAY_COMPONENT -> {
                    simulationLoop.componentManager.insertSevenSegmentDisplay()
                }

                ComponentBottomSheet.BCD_DISPLAY_COMPONENT->{
                    simulationLoop.componentManager.insertBCDDisplay()
                }

                ComponentBottomSheet.TEXT_COMPONENT -> {
                    LabelDialog(requireContext(), object : IDialogLabelListener {
                        override fun onCompleted(text: String, fontSize:Int) {
                            simulationLoop.componentManager.insertCLabel(text,fontSize)
                        }

                        override fun onCancelled() {

                        }

                    }).show()
                }
                ComponentBottomSheet.FULL_ADDER_COMPONENT -> {
                    simulationLoop.componentManager.insertCFullAdder()
                }

                ComponentBottomSheet.HALF_ADDER_COMPONENT->{
                    simulationLoop.componentManager.insertCHalfAdder()
                }

                ComponentBottomSheet.MULTIPLEXER_1_2_COMPONENT->{
                    simulationLoop.componentManager.insertCMultiplexer21()
                }
                ComponentBottomSheet.MULTIPLEXER_1_4_COMPONENT->{
                    simulationLoop.componentManager.insertCMultiplexer41()
                }
                ComponentBottomSheet.MULTIPLEXER_1_8_COMPONENT->{
                    simulationLoop.componentManager.insertCMultiplexer81()
                }
                ComponentBottomSheet.MULTIPLEXER_1_16_COMPONENT->{
                    simulationLoop.componentManager.insertCMultiplexer161()
                }
                ComponentBottomSheet.DEMULTIPLEXER_2_1_COMPONENT->{
                    simulationLoop.componentManager.insertCDeMultiplexer12()
                }
                ComponentBottomSheet.DEMULTIPLEXER_4_1_COMPONENT->{
                    simulationLoop.componentManager.insertCDeMultiplexer14()
                }
                ComponentBottomSheet.DEMULTIPLEXER_8_1_COMPONENT->{
                    simulationLoop.componentManager.insertCDeMultiplexer18()
                }
                ComponentBottomSheet.DEMULTIPLEXER_16_1_COMPONENT->{
                    simulationLoop.componentManager.insertCDeMultiplexer116()
                }
                ComponentFloatingBottomSheet.ENCODER_16_4_COMPONENT ->{
                    simulationLoop.componentManager.insertCEncoder164()
                }
                ComponentFloatingBottomSheet.ENCODER_8_3_COMPONENT ->{
                    simulationLoop.componentManager.insertCEncoder83()
                }
                ComponentFloatingBottomSheet.ENCODER_4_2_COMPONENT ->{
                    simulationLoop.componentManager.insertCEncoder42()
                }
                ComponentFloatingBottomSheet.DECODER_4_16_COMPONENT ->{
                    simulationLoop.componentManager.insertCDecoder416()
                }
                ComponentFloatingBottomSheet.DECODER_3_8_COMPONENT ->{
                    simulationLoop.componentManager.insertCDecoder38()
                }
                ComponentFloatingBottomSheet.DECODER_2_4_COMPONENT ->{
                    simulationLoop.componentManager.insertCDecoder23()
                }
                ComponentFloatingBottomSheet.IMPORT_INTEGRATED_CIRCUIT ->{
                    ProjectListDialog(requireContext(),object : RecentAdapter.OnItemClickListener{
                        override fun onClick(item: RecentItem) {
                            ImportAsDialog(requireContext(), object : ImportAsDialog.ImportModeListener{
                                override fun mode(id: Int) {
                                    when(id){
                                        ImportAsDialog.MASKED_IC->{
                                            simulationLoop.componentManager.importIntegratedCircuit(ProjectOptions(File(item.path).name, item.title,item.description,item.path,item.lastModified,ProjectOptions.OPEN), true)
                                        }
                                        ImportAsDialog.UNMASKED_IC->{
                                            simulationLoop.componentManager.importIntegratedCircuit(ProjectOptions(File(item.path).name, item.title,item.description,item.path,item.lastModified,ProjectOptions.OPEN))
                                        }
                                    }
                                }
                            }).show()

                        }
                        override fun onDelete(item: RecentItem, index:Int) {

                        }
                    }).show()
                }

                ComponentFloatingBottomSheet.INTEGRATED_CIRCUIT_INPUT_TOP->{
                    simulationLoop.componentManager.insertIOCircuitInput(CCircuitIO.INPUT_TOP)
                }
                ComponentFloatingBottomSheet.INTEGRATED_CIRCUIT_INPUT_BOTTOM->{
                    simulationLoop.componentManager.insertIOCircuitInput(CCircuitIO.INPUT_BOTTOM)
                }
                ComponentFloatingBottomSheet.INTEGRATED_CIRCUIT_INPUT_LEFT->{
                    simulationLoop.componentManager.insertIOCircuitInput(CCircuitIO.INPUT_LEFT)
                }
                ComponentFloatingBottomSheet.INTEGRATED_CIRCUIT_INPUT_RIGHT->{
                    simulationLoop.componentManager.insertIOCircuitInput(CCircuitIO.INPUT_RIGHT)
                }

                ComponentFloatingBottomSheet.INTEGRATED_CIRCUIT_OUTPUT_TOP->{
                    simulationLoop.componentManager.insertIOCircuitInput(CCircuitIO.OUTPUT_TOP)
                }
                ComponentFloatingBottomSheet.INTEGRATED_CIRCUIT_OUTPUT_BOTTOM->{
                    simulationLoop.componentManager.insertIOCircuitInput(CCircuitIO.OUTPUT_BOTTOM)
                }
                ComponentFloatingBottomSheet.INTEGRATED_CIRCUIT_OUTPUT_LEFT->{
                    simulationLoop.componentManager.insertIOCircuitInput(CCircuitIO.OUTPUT_LEFT)
                }
                ComponentFloatingBottomSheet.INTEGRATED_CIRCUIT_OUTPUT_RIGHT->{
                    simulationLoop.componentManager.insertIOCircuitInput(CCircuitIO.OUTPUT_RIGHT)
                }

            }
        }
        return initializeForView(simulationLoop, configuration)
    }
    override fun onPause() {
        super.onPause()
    }
}
