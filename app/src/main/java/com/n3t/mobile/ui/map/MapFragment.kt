package com.n3t.mobile.ui.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mapbox.android.gestures.MoveGestureDetector
import com.mapbox.android.gestures.StandardScaleGestureDetector
import com.mapbox.android.gestures.ShoveGestureDetector
import com.mapbox.geojson.Feature
import com.mapbox.geojson.FeatureCollection
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.ImageHolder
import com.mapbox.maps.MapView
import com.mapbox.maps.RenderedQueryGeometry
import com.mapbox.maps.RenderedQueryOptions
import com.mapbox.maps.Style
import com.mapbox.maps.extension.style.expressions.dsl.generated.literal
import com.mapbox.maps.extension.style.layers.addLayer
import com.mapbox.maps.extension.style.layers.generated.SymbolLayer
import com.mapbox.maps.extension.style.layers.properties.generated.IconRotationAlignment
import com.mapbox.maps.extension.style.sources.addSource
import com.mapbox.maps.extension.style.sources.generated.GeoJsonSource
import com.mapbox.maps.extension.style.sources.generated.geoJsonSource
import com.mapbox.maps.extension.style.sources.getSource
import com.mapbox.maps.plugin.LocationPuck2D
import com.mapbox.maps.plugin.PuckBearing
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.maps.plugin.animation.camera
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.maps.plugin.attribution.attribution
import com.mapbox.maps.plugin.compass.compass
import com.mapbox.maps.plugin.gestures.OnMoveListener
import com.mapbox.maps.plugin.gestures.OnScaleListener
import com.mapbox.maps.plugin.gestures.OnShoveListener
import com.mapbox.maps.plugin.gestures.gestures
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.logo.logo
import com.mapbox.maps.plugin.scalebar.scalebar
import com.n3t.mobile.R
import com.n3t.mobile.data.model.common.MapStyleURL
import com.n3t.mobile.data.model.common.getStyleUrl
import com.n3t.mobile.data.model.place.StationModel
import com.n3t.mobile.data.model.place.StationProvider
import com.n3t.mobile.databinding.FragmentMapBinding
import com.n3t.mobile.domain.model.VoiceAssistantIntent
import com.n3t.mobile.ui.map.widget.ChooseMapTypeFragment
import com.n3t.mobile.ui.map.widget.StationInfoBottomSheet
import com.n3t.mobile.ui.search.SearchActivity
import com.n3t.mobile.utils.location.LocationPermissionHelper
import com.n3t.mobile.utils.location.MyLocationManager
import com.n3t.mobile.utils.Constants
import com.n3t.mobile.utils.voice.SpeechRecognizerManager
import com.n3t.mobile.utils.voice.TextToSpeechManager
import com.n3t.mobile.core.mapbox.navigation.NavigationLocationProvider
import com.n3t.mobile.ui.setting.SettingActivity
import com.n3t.mobile.view_model.map.MapViewModel
import com.n3t.mobile.view_model.voice.VoiceAssistantViewModel
import com.n3t.mobile.data.datasources.local.AppStore
import com.n3t.mobile.data.model.place_flow.CoordinateModel
import com.n3t.mobile.ui.routing.RoutingActivity
import com.n3t.mobile.ui.save_place.SavePlaceActivity
import com.n3t.mobile.data.model.place_flow.PlaceDetailUiModel
import com.n3t.mobile.ui.moving_history.MoveHistoryActivity
import com.n3t.mobile.utils.extensions.setSafeOnClickListener
import com.n3t.mobile.view_model.license_plate.LicensePlateViewModel
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.activityViewModel
import com.n3t.mobile.data.repositories.PlaceRepository
import com.n3t.mobile.data.model.api_util.whenLeftRight
import com.n3t.mobile.view_model.setting.AppSettingViewModel

/**
 * MapFragment — displays Mapbox map with location tracking, gestures, bottom sheet dashboard,
 * station display, search/routing, and map type switching.
 */
class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private val mapViewModel: MapViewModel by activityViewModel()
    private val voiceAssistantViewModel: VoiceAssistantViewModel by activityViewModel()
    private val licensePlateViewModel: LicensePlateViewModel by activityViewModel()
    private val appSettingViewModel: AppSettingViewModel by inject()
    private val appStore: AppStore by inject()
    private val placeRepository: PlaceRepository by inject()

    // Map references
    private lateinit var mapView: MapView
    private var pointAnnotationManager: PointAnnotationManager? = null

    // Location
    private var locationManager: MyLocationManager? = null
    private var permissionHelper: LocationPermissionHelper? = null
    private val navigationLocationProvider = NavigationLocationProvider()

    // Voice Assistant
    private var speechRecognizerManager: SpeechRecognizerManager? = null
    private var ttsManager: TextToSpeechManager? = null

    // Permission launcher for RECORD_AUDIO
    private val recordAudioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startVoiceAssistant()
        } else {
            Toast.makeText(requireContext(), R.string.msg_need_record_permission, Toast.LENGTH_SHORT).show()
        }
    }

    // State
    private var isFollowCamera: Boolean = true
    private var isPitch: Boolean = false

    // Constants
    companion object {
        private const val FLY_DURATION = 800L

        // Station layer/source IDs
        private const val STATION_SOURCE_ID = "station_source"
        private const val STATION_LAYER_ID = "station_layer"
        private const val CHARGE_STATION_ICON = "charge_station_icon"
        private const val FUEL_STATION_ICON = "fuel_station_icon"
    }

    // region Lifecycle

    /** Xu ly nghiep vu cua ham onCreateView. */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    /** Xu ly nghiep vu cua ham onViewCreated. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mapView = binding.mapView
        locationManager = MyLocationManager(requireContext())
        permissionHelper = LocationPermissionHelper(requireContext())

        setupMap()
        setupUI()
        setupBottomSheet()
        setupGestureListeners()
        listenAppEvents()
        observeViewModel()

        // Initialize TTS
        ttsManager = TextToSpeechManager(requireContext())
    }

    /** Xu ly nghiep vu cua ham onStart. */
    override fun onStart() {
        super.onStart()
    }

    /** Xu ly nghiep vu cua ham onStop. */
    override fun onStop() {
        super.onStop()
    }

    /** Xu ly nghiep vu cua ham onDestroyView. */
    override fun onDestroyView() {
        locationManager?.stopLocationUpdates()
        speechRecognizerManager?.destroy()
        speechRecognizerManager = null
        ttsManager?.shutdown()
        ttsManager = null
        pointAnnotationManager = null
        _binding = null
        super.onDestroyView()
    }

    // endregion

    // region Feature 1: Map Display

    /** Xu ly nghiep vu cua ham setupMap. */
    private fun setupMap() {
        // Hide Mapbox UI chrome
        mapView.apply {
            logo.enabled = false
            attribution.enabled = false
            compass.enabled = false
            scalebar.enabled = false
        }

        mapView.setMaximumFps(30)

        // Setup location puck unconditionally
        setupLocationPuck()
        startLocationTracking()

        // Load custom map style
        val styleUrl = appSettingViewModel.mapStyleURLStr.value ?: mapViewModel.getCurrentStyleUrl()
        mapView.mapboxMap.loadStyle(styleUrl) { style ->
            setupMapStyle(style)
            addStationImages(style)
        }
    }

    /** Xu ly nghiep vu cua ham setupMapStyle. */
    private fun setupMapStyle(style: Style) {
        // Apply light preset based on theme
        val isDark = appSettingViewModel.isDarkMode.value ?: false
        val preset = if (isDark) "night" else "day"
        val styleImportId = style.getStyleImports().firstOrNull()?.id
        styleImportId?.let {
            style.setStyleImportConfigProperty(it, "lightPreset", com.mapbox.bindgen.Value.valueOf(preset))
        }
    }

    /** Xu ly nghiep vu cua ham reloadMapStyle. */
    private fun reloadMapStyle(styleUrl: String) {
        mapView.mapboxMap.loadStyle(styleUrl) { style ->
            setupMapStyle(style)
            addStationImages(style)
            // Re-render station markers after style reload
            val stations = mapViewModel.stations.value
            if (stations.isNotEmpty()) {
                renderStationMarkers(stations)
            }
        }
    }

    // endregion

    // region Feature 2: Location Puck

    /** Xu ly nghiep vu cua ham setupLocationPuck. */
    private fun setupLocationPuck() {
        mapView.location.apply {
            updateSettings {
                enabled = true
                pulsingEnabled = true
                puckBearingEnabled = true
                puckBearing = PuckBearing.HEADING
                showAccuracyRing = true
            }
            setLocationProvider(navigationLocationProvider)

            val iconNavigationArrow = ImageHolder.from(R.drawable.ic_navigation_arrow)
            val topImage = ImageHolder.from(R.drawable.ic_navigation_puck_background)
            locationPuck = LocationPuck2D(
                topImage = iconNavigationArrow,
                bearingImage = topImage,
                shadowImage = topImage,
                scaleExpression = literal(1.4).toJson()
            )
        }
    }

    // endregion

    // region Feature 3: Camera Follow + Location Tracking

    @SuppressLint("MissingPermission")
    /** Xu ly nghiep vu cua ham startLocationTracking. */
    private fun startLocationTracking() {
        if (permissionHelper?.isLocationPermissionGranted() != true) return

        // Get last known location first for immediate camera update
        locationManager?.getLastKnownLocation { location ->
            location?.let {
                mapViewModel.updateLocation(it)
                navigationLocationProvider.changePosition(it)
                jumpToLocation(it)
            }
        }

        // Start continuous updates
        locationManager?.startLocationUpdates { location ->
            mapViewModel.updateLocation(location)
            navigationLocationProvider.changePosition(location)
            setGofaCamera(location, location.bearing.toDouble())
        }
    }

    /** Xu ly nghiep vu cua ham jumpToLocation. */
    private fun jumpToLocation(location: Location) {
        val center = Point.fromLngLat(location.longitude, location.latitude)
        mapView.mapboxMap.setCamera(
            CameraOptions.Builder()
                .center(center)
                .zoom(Constants.DEFAULT_MAP_ZOOM_LEVEL)
                .bearing(location.bearing.toDouble())
                .pitch(if (isPitch) mapView.mapboxMap.cameraState.pitch else 0.0)
                .build()
        )
    }

    /** Xu ly nghiep vu cua ham flyToLocation. */
    private fun flyToLocation(location: Location, duration: Long = FLY_DURATION) {
        val center = Point.fromLngLat(location.longitude, location.latitude)
        mapView.camera.flyTo(
            CameraOptions.Builder()
                .center(center)
                .zoom(Constants.TINY_MAP_ZOOM_LEVEL)
                .bearing(location.bearing.toDouble())
                .pitch(if (isPitch) mapView.mapboxMap.cameraState.pitch else 0.0)
                .build(),
            MapAnimationOptions.Builder()
                .duration(duration)
                .build()
        )
    }

    /** Xu ly nghiep vu cua ham setGofaCamera. */
    private fun setGofaCamera(trueLocation: Location, bearing: Double) {
        if (!isFollowCamera) return

        var pitch = mapView.mapboxMap.cameraState.pitch
        var zoom = mapView.mapboxMap.cameraState.zoom

        val currentSpeed = trueLocation.speed // Speed in m/s
        val minSpeedToActionMs = Constants.MIN_USER_SPEED_TO_ACTION / 3.6

        if (currentSpeed > minSpeedToActionMs) {
            pitch = if (!isPitch) Constants.DEFAULT_MAP_PITCH else pitch
            zoom = if (zoom == Constants.TINY_MAP_ZOOM_LEVEL) Constants.DEFAULT_MAP_ZOOM_LEVEL else zoom
        } else {
            pitch = if (!isPitch) Constants.MIN_MAP_PITCH else pitch
            zoom = if (zoom <= Constants.TINY_MAP_ZOOM_LEVEL) Constants.TINY_MAP_ZOOM_LEVEL else zoom
        }

        val point = Point.fromLngLat(trueLocation.longitude, trueLocation.latitude)

        val cameraOptions = if (currentSpeed < minSpeedToActionMs) {
            CameraOptions.Builder()
                .center(point)
                .pitch(pitch)
                .zoom(zoom)
                .build()
        } else {
            CameraOptions.Builder()
                .center(point)
                .pitch(pitch)
                .bearing(bearing)
                .zoom(zoom)
                .build()
        }

        val animationOptions = MapAnimationOptions.Builder()
            .duration(1000)
            .interpolator(android.view.animation.LinearInterpolator())
            .build()

        mapView.camera.easeTo(cameraOptions, animationOptions)
    }

    /** Xu ly nghiep vu cua ham focusToMyLocation. */
    private fun focusToMyLocation() {
        isPitch = false
        isFollowCamera = true
        mapViewModel.setFollowingCamera(true)
        binding.btnMyLocation.visibility = View.GONE

        val currentLocation = mapViewModel.currentLocation.value
        if (currentLocation != null) {
            flyToLocation(currentLocation)
        } else {
            locationManager?.getLastKnownLocation { location ->
                location?.let {
                    mapViewModel.updateLocation(it)
                    navigationLocationProvider.changePosition(it)
                    flyToLocation(it)
                }
            }
        }
    }

    /** Xu ly nghiep vu cua ham onCameraTrackingDismissed. */
    private fun onCameraTrackingDismissed() {
        isFollowCamera = false
        mapViewModel.setFollowingCamera(false)
    }

    // endregion

    // region Feature 4: Gesture Listeners

    /** Xu ly nghiep vu cua ham setupGestureListeners. */
    private fun setupGestureListeners() {
        // Move listener — detect user drag
        mapView.gestures.addOnMoveListener(object : OnMoveListener {
            /** Xu ly nghiep vu cua ham onMoveBegin. */
            override fun onMoveBegin(detector: MoveGestureDetector) {}

            /** Xu ly nghiep vu cua ham onMove. */
            override fun onMove(detector: MoveGestureDetector): Boolean {
                onCameraTrackingDismissed()
                binding.btnMyLocation.visibility = View.VISIBLE
                return false
            }

            /** Xu ly nghiep vu cua ham onMoveEnd. */
            override fun onMoveEnd(detector: MoveGestureDetector) {
                // Refresh station markers when map pans
                if (mapViewModel.stationProvider != StationProvider.NONE) {
                    val center = mapView.mapboxMap.cameraState.center
                    val zoom = mapView.mapboxMap.cameraState.zoom
                    mapViewModel.fetchStations(center.latitude(), center.longitude(), zoom)
                }
            }
        })

        // Click listener — check station markers first, then handle other clicks
        mapView.gestures.addOnMapClickListener { point ->
            handleMapClick(point)
            false
        }

        // Long click listener — drop pin
        mapView.gestures.addOnMapLongClickListener { point ->
            dropPinAtPoint(point)
            true
        }

        // Shove listener — detect pitch changes
        mapView.gestures.addOnShoveListener(object : OnShoveListener {
            /** Xu ly nghiep vu cua ham onShoveBegin. */
            override fun onShoveBegin(detector: ShoveGestureDetector) {}
            /** Xu ly nghiep vu cua ham onShove. */
            override fun onShove(detector: ShoveGestureDetector) {
                isPitch = true
            }
            /** Xu ly nghiep vu cua ham onShoveEnd. */
            override fun onShoveEnd(detector: ShoveGestureDetector) {}
        })

        // Scale listener — detect zoom changes
        mapView.gestures.addOnScaleListener(object : OnScaleListener {
            /** Xu ly nghiep vu cua ham onScaleBegin. */
            override fun onScaleBegin(detector: StandardScaleGestureDetector) {}
            /** Xu ly nghiep vu cua ham onScale. */
            override fun onScale(detector: StandardScaleGestureDetector) {}
            /** Xu ly nghiep vu cua ham onScaleEnd. */
            override fun onScaleEnd(detector: StandardScaleGestureDetector) {}
        })
    }

    /**
     * Handle map click: query rendered features on station layer.
     * If a station marker was tapped, show the StationInfoBottomSheet.
     */
    private fun handleMapClick(point: Point) {
        val screenPoint = mapView.mapboxMap.pixelForCoordinate(point)

        mapView.mapboxMap.queryRenderedFeatures(
            RenderedQueryGeometry(screenPoint),
            RenderedQueryOptions(listOf(STATION_LAYER_ID), null)
        ) { expected ->
            expected.value?.let { features ->
                if (features.isEmpty()) return@queryRenderedFeatures

                val feature = features.first().queriedFeature.feature
                val id = feature.getStringProperty("id")
                if (id != null) {
                    val chosenStation =
                        mapViewModel.stations.value.firstOrNull { it.id.toString() == id }
                    if (chosenStation != null) {
                        mapViewModel.chosenStation = chosenStation
                        showStationInfoBottomSheet(chosenStation)
                        return@queryRenderedFeatures
                    }
                }
            }
        }

        // Clear any destination annotations
        pointAnnotationManager?.deleteAll()
    }

    /**
     * Show the StationInfoBottomSheet for the given station.
     */
    private fun showStationInfoBottomSheet(station: StationModel) {
        val bottomSheet = StationInfoBottomSheet.newInstance(
            station = station,
            provider = mapViewModel.stationProvider
        )
        bottomSheet.show(childFragmentManager, "StationInfoBottomSheet")
    }

    /** Xu ly nghiep vu cua ham dropPinAtPoint. */
    private fun dropPinAtPoint(point: Point) {
        // Clear previous pins
        pointAnnotationManager?.deleteAll()

        // Create annotation manager if needed
        if (pointAnnotationManager == null) {
            pointAnnotationManager = mapView.annotations.createPointAnnotationManager()
        }

        val icon = AppCompatResources.getDrawable(requireContext(), R.drawable.ic_map_location_pin)
        icon?.let { drawable ->
            val bitmap = com.n3t.mobile.utils.getBitmapFromDrawable(drawable)
            bitmap?.let {
                val options = PointAnnotationOptions()
                    .withPoint(point)
                    .withIconImage(it)
                pointAnnotationManager?.create(options)
            }
        }

        // Show my location button since we moved away from tracking
        onCameraTrackingDismissed()
        binding.btnMyLocation.visibility = View.VISIBLE
    }

    // endregion

    // region Feature 6: Bottom Sheet Dashboard

    /** Xu ly nghiep vu cua ham setupBottomSheet. */
    private fun setupBottomSheet() {
        val bottomSheet = binding.bottomSheetDashboard.root
        val bottomSheetBehavior = BottomSheetBehavior.from<LinearLayout>(bottomSheet)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED

        bottomSheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            /** Xu ly nghiep vu cua ham onStateChanged. */
            override fun onStateChanged(bottomSheet: View, newState: Int) {}
            /** Xu ly nghiep vu cua ham onSlide. */
            override fun onSlide(bottomSheet: View, slideOffset: Float) {}
        })
    }

    /** Xu ly nghiep vu cua ham setupUI. */
    private fun setupUI() {
        // Setup PlaceTypeSession widget
        binding.bottomSheetDashboard.widgetSessionPlaceType.setupData()
        
        // Setup Search Fine (License Plate) widget
        binding.bottomSheetDashboard.searchFineWidget.setUpData()
        binding.bottomSheetDashboard.btnTravelHistory.setOnClickListener {
            val intent = Intent(requireContext(), MoveHistoryActivity::class.java)
            startActivity(intent)
        }
    }

    // endregion

    // region Feature 7: Search & Routing + App Events

    /** Xu ly nghiep vu cua ham listenAppEvents. */
    private fun listenAppEvents() {
        // My Location button
        binding.btnMyLocation.setOnClickListener {
            focusToMyLocation()
        }

        // Search bar → launch SearchActivity
        binding.bottomSheetDashboard.searchBar.setOnClickListener {
            val intent = Intent(requireContext(), SearchActivity::class.java)
            startActivity(intent)
        }

        // Settings button
        binding.bottomSheetDashboard.btnSetting.setOnClickListener {
            val intent = Intent(requireContext(), SettingActivity::class.java)
            startActivity(intent)
        }

        // Map type button → show ChooseMapTypeFragment
        binding.btnMapType.setSafeOnClickListener {
            val tag = "ChooseMapTypeFragment"
            val existingFragment =
                childFragmentManager.findFragmentByTag(tag) as? BottomSheetDialogFragment

            if (existingFragment != null && existingFragment.isAdded) {
                // Nếu đang hiển thị thì không làm gì hoặc dismiss
                return@setSafeOnClickListener
            }

            val bottomSheet = ChooseMapTypeFragment()
            bottomSheet.show(childFragmentManager, tag)
        }

        // Station buttons — Fuel
        binding.bottomSheetDashboard.widgetSessionPlaceType.binding.btnFuel.setOnClickListener {
            toggleStation(StationProvider.FUEL)
        }

        // Station buttons — Charge
        binding.bottomSheetDashboard.widgetSessionPlaceType.binding.btnCharge.setOnClickListener {
            toggleStation(StationProvider.CHARGE)
        }

        // --- Saved Locations ---
        binding.bottomSheetDashboard.widgetSessionPlaceType.binding.apply {
            btnHouse.setOnClickListener {
                val home = appStore.getHomePlaceDetail()
                if (home == null) {
                    Toast.makeText(requireContext(), R.string.msg_no_home, Toast.LENGTH_SHORT).show()
                } else {
                    navigateToRouting(home)
                }
            }

            btnOffice.setOnClickListener {
                val office = appStore.getOfficePlaceDetail()
                if (office == null) {
                    Toast.makeText(requireContext(), R.string.msg_no_office, Toast.LENGTH_SHORT).show()
                } else {
                    navigateToRouting(office)
                }
            }

            btnSaved.setOnClickListener {
                val intent = Intent(requireContext(), SavePlaceActivity::class.java)
                startActivity(intent)
            }
        }

        // --- Voice Assistant ---
        binding.btnBot.setOnClickListener {
            onBotClicked()
        }

        binding.voiceAssistantOverlay.onCloseClick = {
            dismissVoiceAssistant()
        }
    }

    // region Feature: Voice Assistant

    /** Xu ly nghiep vu cua ham onBotClicked. */
    private fun onBotClicked() {
        val ctx = context ?: return
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startVoiceAssistant()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    /** Xu ly nghiep vu cua ham startVoiceAssistant. */
    private fun startVoiceAssistant() {
        voiceAssistantViewModel.startListening()

        speechRecognizerManager?.destroy()
        speechRecognizerManager = SpeechRecognizerManager(
            context = requireContext(),
            listener = object : SpeechRecognizerManager.Listener {
                /** Xu ly nghiep vu cua ham onReadyForSpeech. */
                override fun onReadyForSpeech() {}

                /** Xu ly nghiep vu cua ham onPartialResult. */
                override fun onPartialResult(partialText: String) {
                    voiceAssistantViewModel.onPartialResult(partialText)
                }

                /** Xu ly nghiep vu cua ham onResult. */
                override fun onResult(text: String) {
                    voiceAssistantViewModel.onSpeechResult(text)
                }

                /** Xu ly nghiep vu cua ham onError. */
                override fun onError(errorCode: Int, errorMessage: String) {
                    voiceAssistantViewModel.onSpeechError(errorMessage)
                    Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
                }

                /** Xu ly nghiep vu cua ham onEndOfSpeech. */
                override fun onEndOfSpeech() {}
            }
        )
        speechRecognizerManager?.startListening()
    }

    /** Xu ly nghiep vu cua ham dismissVoiceAssistant. */
    private fun dismissVoiceAssistant() {
        speechRecognizerManager?.destroy()
        ttsManager?.stop()
        voiceAssistantViewModel.dismiss()
    }

    /** Xu ly nghiep vu cua ham executeVoiceIntent. */
    private fun executeVoiceIntent(intent: VoiceAssistantIntent) {
        when (intent) {
            is VoiceAssistantIntent.NavigateHome -> {
                val home = appStore.getHomePlaceDetail()
                if (home != null) {
                    ttsManager?.speak("Đang dẫn đường về nhà") {
                        activity?.runOnUiThread {
                            voiceAssistantViewModel.onIntentExecuted()
                            navigateToRouting(home)
                        }
                    }
                } else {
                    ttsManager?.speak("Bạn chưa cài đặt địa chỉ nhà") {
                        activity?.runOnUiThread { voiceAssistantViewModel.onIntentExecuted() }
                    }
                }
            }
            is VoiceAssistantIntent.NavigateOffice -> {
                val office = appStore.getOfficePlaceDetail()
                if (office != null) {
                    ttsManager?.speak("Đang dẫn đường đến cơ quan") {
                        activity?.runOnUiThread {
                            voiceAssistantViewModel.onIntentExecuted()
                            navigateToRouting(office)
                        }
                    }
                } else {
                    ttsManager?.speak("Bạn chưa cài đặt địa chỉ cơ quan") {
                        activity?.runOnUiThread { voiceAssistantViewModel.onIntentExecuted() }
                    }
                }
            }
            is VoiceAssistantIntent.NavigateTo -> {
                ttsManager?.speak("Đang tìm kiếm và dẫn đường đến ${intent.destination}") {
                    activity?.runOnUiThread {
                        voiceAssistantViewModel.onIntentExecuted()
                        
                        viewLifecycleOwner.lifecycleScope.launch {
                            val locationStr = mapViewModel.currentLocation.value?.let { CoordinateModel(it.latitude, it.longitude) }
                            val result = placeRepository.searchSuggestions(intent.destination, locationStr, "")
                            result.whenLeftRight(
                                left = {
                                    Toast.makeText(requireContext(), "Không tìm thấy địa điểm", Toast.LENGTH_SHORT).show()
                                },
                                right = { suggestions ->
                                    val first = suggestions.firstOrNull()
                                    if (first != null) {
                                        viewLifecycleOwner.lifecycleScope.launch {
                                            val detailResult = placeRepository.getPlaceDetail(first.placeId, "")
                                            detailResult.whenLeftRight(
                                                left = {
                                                    Toast.makeText(requireContext(), "Không thể lấy chi tiết địa điểm", Toast.LENGTH_SHORT).show()
                                                },
                                                right = { detail ->
                                                    navigateToRouting(detail)
                                                }
                                            )
                                        }
                                    } else {
                                        Toast.makeText(requireContext(), "Không tìm thấy địa điểm", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                    }
                }
            }
            is VoiceAssistantIntent.CheckFine -> {
                ttsManager?.speak("Đang tra cứu phạt nguội biển số ${intent.licensePlate}") {
                    activity?.runOnUiThread {
                        voiceAssistantViewModel.onIntentExecuted()
                        licensePlateViewModel.licensePlatesQuery(intent.licensePlate)
                    }
                }
            }
            is VoiceAssistantIntent.GeneralResponse -> {
                ttsManager?.speak(intent.message) {
                    activity?.runOnUiThread { voiceAssistantViewModel.onIntentExecuted() }
                }
            }
            is VoiceAssistantIntent.Unknown -> {
                ttsManager?.speak("Xin lỗi, tôi không hiểu yêu cầu") {
                    activity?.runOnUiThread { voiceAssistantViewModel.onIntentExecuted() }
                }
            }
        }
    }

    // endregion

    /** Xu ly nghiep vu cua ham navigateToRouting. */
    private fun navigateToRouting(destination: PlaceDetailUiModel) {
        val currentLocation = mapViewModel.currentLocation.value
        if (currentLocation == null) {
            Toast.makeText(requireContext(), R.string.msg_wait_gps, Toast.LENGTH_SHORT).show()
            return
        }

        startActivity(
            RoutingActivity.newIntent(
                context = requireContext(),
                origin = CoordinateModel(currentLocation.latitude, currentLocation.longitude),
                destination = destination.coordinate,
                destinationName = destination.name,
                destinationAddress = destination.formattedAddress
            )
        )
    }

    // endregion

    // region Feature 8: Station Display

    /** Xu ly nghiep vu cua ham addStationImages. */
    private fun addStationImages(style: Style) {
        // Add fuel station icon
        ResourcesCompat.getDrawable(resources, R.drawable.ic_gas_station, null)?.let { drawable ->
            val bitmap = com.n3t.mobile.utils.getBitmapFromDrawable(drawable)
            bitmap?.let {
                if (style.getStyleImage(FUEL_STATION_ICON) != null) {
                    style.removeStyleImage(FUEL_STATION_ICON)
                }
                style.addImage(FUEL_STATION_ICON, it)
            }
        }

        // Add charge station icon
        ResourcesCompat.getDrawable(resources, R.drawable.ic_electric_station, null)?.let { drawable ->
            val bitmap = com.n3t.mobile.utils.getBitmapFromDrawable(drawable)
            bitmap?.let {
                if (style.getStyleImage(CHARGE_STATION_ICON) != null) {
                    style.removeStyleImage(CHARGE_STATION_ICON)
                }
                style.addImage(CHARGE_STATION_ICON, it)
            }
        }
    }

    /**
     * Toggle station type. If same type, toggle off. Otherwise switch and fetch.
     */
    private fun toggleStation(provider: StationProvider) {
        if (mapViewModel.stationProvider == provider) {
            // Toggle off
            removeStationLayer()
            mapViewModel.stationProvider = StationProvider.NONE
            mapViewModel.clearStations()
            return
        }

        mapViewModel.stationProvider = provider

        // Fetch stations from API based on current map center
        val center = mapView.mapboxMap.cameraState.center
        val zoom = mapView.mapboxMap.cameraState.zoom
        mapViewModel.fetchStations(center.latitude(), center.longitude(), zoom, isCompulsory = true)
    }

    /**
     * Render station markers from a list of StationModels.
     * Creates GeoJSON features with "id" property for queryRenderedFeatures lookup.
     */
    private fun renderStationMarkers(stations: List<StationModel>) {
        val style = mapView.mapboxMap.style ?: return
        val provider = mapViewModel.stationProvider
        if (provider == StationProvider.NONE) return

        val iconName = if (provider == StationProvider.CHARGE) CHARGE_STATION_ICON else FUEL_STATION_ICON

        // Build features
        val features = ArrayList<Feature>()
        stations.forEach { station ->
            val lon = station.position?.firstOrNull()
            val lat = station.position?.lastOrNull()
            if (lat != null && lon != null) {
                val feature = Feature.fromGeometry(Point.fromLngLat(lon, lat))
                feature.addStringProperty("id", station.id.toString())
                features.add(feature)
            }
        }

        // Remove old layer/source
        removeStationLayer()

        // Add source
        val source = GeoJsonSource.Builder(STATION_SOURCE_ID)
            .featureCollection(FeatureCollection.fromFeatures(features))
            .build()
        style.addSource(source)

        // Add symbol layer
        val layer = SymbolLayer(STATION_LAYER_ID, STATION_SOURCE_ID)
            .iconAllowOverlap(true)
            .iconIgnorePlacement(true)
            .iconRotationAlignment(IconRotationAlignment.VIEWPORT)
            .iconImage(iconName)
            .iconSize(0.6)
        layer.slot("top")
        style.addLayer(layer)
    }

    /** Xu ly nghiep vu cua ham removeStationLayer. */
    private fun removeStationLayer() {
        val style = mapView.mapboxMap.style ?: return
        if (style.styleLayerExists(STATION_LAYER_ID)) {
            style.removeStyleLayer(STATION_LAYER_ID)
        }
        if (style.styleSourceExists(STATION_SOURCE_ID)) {
            style.removeStyleSource(STATION_SOURCE_ID)
        }
    }

    // endregion

    // region Feature 12: Observe ViewModel (Map Style + Stations)

    /** Xu ly nghiep vu cua ham observeViewModel. */
    private fun observeViewModel() {
        // Observe LiveData from AppSettingViewModel outside coroutines
        appSettingViewModel.mapStyleURLStr.observe(viewLifecycleOwner) { styleUrl ->
            reloadMapStyle(styleUrl)
        }

        appSettingViewModel.isDarkMode.observe(viewLifecycleOwner) { isDark ->
            mapView.mapboxMap.style?.let { style ->
                val preset = if (isDark) "night" else "day"
                val styleImportId = style.getStyleImports().firstOrNull()?.id
                styleImportId?.let {
                    style.setStyleImportConfigProperty(it, "lightPreset", com.mapbox.bindgen.Value.valueOf(preset))
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Observe station data changes
                launch {
                    mapViewModel.stations.collect { stations ->
                        if (stations.isNotEmpty()) {
                            renderStationMarkers(stations)
                        } else if (mapViewModel.stationProvider == StationProvider.NONE) {
                            removeStationLayer()
                        }
                    }
                }

                // Observe Voice Assistant UI state
                launch {
                    voiceAssistantViewModel.uiState.collect { state ->
                        val overlay = binding.voiceAssistantOverlay
                        overlay.visibility = if (state.isOverlayVisible) View.VISIBLE else View.GONE
                        overlay.onChangebotInteractionState(state.interactionState)

                        if (state.recognizedText.isNotBlank()) {
                            overlay.changeRecongizedText(state.recognizedText)
                        }
                        if (state.responseText.isNotBlank()) {
                            overlay.changeRecongizedText(state.responseText)
                        }

                        state.errorMessage?.let { msg ->
                            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                // Observe Voice Assistant intent events
                launch {
                    voiceAssistantViewModel.intentEvent.collect { intent ->
                        executeVoiceIntent(intent)
                    }
                }
            }
        }
    }

    // endregion
}
