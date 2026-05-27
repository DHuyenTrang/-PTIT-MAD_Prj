package com.n3t.mobile.ui.moving_history

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.n3t.mobile.R
import com.n3t.mobile.core.mapbox.location.replay.ReplayLocationProvider
import com.n3t.mobile.data.model.tracking.TrackingHistoryInformation
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import com.n3t.mobile.databinding.FragmentMoveHistoryDetailBinding
import com.n3t.mobile.databinding.ViewGofaDestinationAnnotationBinding
import com.n3t.mobile.ui.moving_history.widget.BottomSheetChangeSpeed
import com.mapbox.maps.MapView
import com.mapbox.maps.ImageHolder
import com.mapbox.maps.plugin.LocationPuck2D
import com.mapbox.maps.plugin.PuckBearing
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.maps.plugin.animation.camera
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.maps.plugin.locationcomponent.location
import com.n3t.mobile.utils.extensions.getBitmap
import com.n3t.mobile.utils.resource.AppColor
import com.n3t.mobile.view_model.moving_history.MovingHistoryDetailViewModel
import com.google.android.material.slider.Slider
import com.mapbox.geojson.Feature
import com.mapbox.geojson.FeatureCollection
import com.mapbox.geojson.LineString
import com.mapbox.geojson.Point
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.Style
import com.mapbox.maps.extension.style.expressions.generated.Expression
import com.mapbox.maps.extension.style.layers.addLayer
import com.mapbox.maps.extension.style.layers.generated.LineLayer
import com.mapbox.maps.extension.style.layers.getLayerAs
import com.mapbox.maps.extension.style.layers.properties.generated.LineCap
import com.mapbox.maps.extension.style.layers.properties.generated.LineJoin
import com.mapbox.maps.extension.style.sources.generated.geoJsonSource
import com.mapbox.maps.extension.style.sources.getSourceAs
import com.mapbox.services.android.navigation.v5.NavigationMapRoute
import com.n3t.mobile.view_model.setting.AppSettingViewModel
import com.n3t.mobile.data.model.common.MapStyleURL
import com.n3t.mobile.data.model.common.getStyleUrl
import org.koin.android.ext.android.inject
import org.koin.android.ext.android.inject

/** Mo ta vai tro cua MoveHistoryDetailFragment trong module hien tai. */
class MoveHistoryDetailFragment : Fragment() {
    private var _binding: FragmentMoveHistoryDetailBinding? = null
    private val appSettingViewModel by inject<AppSettingViewModel>()
    private val movingHistoryDetailViewModel: MovingHistoryDetailViewModel by inject()
    private var mapView: MapView? = null
    private val replayLocationProvider = ReplayLocationProvider()
    private val transitionOptions: (ValueAnimator.() -> Unit) = { duration = 650 }
    private var pointAnnotationManager: PointAnnotationManager? = null

    /** Xu ly nghiep vu cua ham onCreateView. */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMoveHistoryDetailBinding.inflate(inflater, container, false)
        setupMap()

        return _binding?.root
    }

    /** Xu ly nghiep vu cua ham onViewCreated. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        listenAppEvents()
        listenLiveData()
    }

    /** Xu ly nghiep vu cua ham setupMap. */
    private fun setupMap() {
        _binding?.let {
            mapView = it.mapView
            
            // Map style loading will be handled by the observer in listenLiveData()
            setupLocationPuck()
        }
    }

    /** Xu ly nghiep vu cua ham setupLocationPuck. */
    private fun setupLocationPuck() {
        mapView?.location?.apply {
            updateSettings {
                enabled = true
                pulsingEnabled = true
                puckBearingEnabled = true
                puckBearing = PuckBearing.HEADING
                showAccuracyRing = true
            }
            setLocationProvider(replayLocationProvider)

            val iconNavigationArrow = ImageHolder.from(R.drawable.ic_navigation_arrow)
            val topImage = ImageHolder.from(R.drawable.ic_navigation_puck_background)
            locationPuck = LocationPuck2D(
                topImage = iconNavigationArrow,
                bearingImage = topImage,
                shadowImage = topImage,
                scaleExpression = com.mapbox.maps.extension.style.expressions.dsl.generated.literal(1.4).toJson()
            )
        }
    }

    /** Xu ly nghiep vu cua ham drawTrackingHistory. */
    private fun drawTrackingHistory(style: Style) {
        movingHistoryDetailViewModel.historyInformation?.let {
            Log.d("MovingHistory", "drawTrackingHistory called with history size: ${it.size}")
            if (it.size < 2) {
                Log.d("MovingHistory", "Skip drawing: history size < 2")
                return
            }

            val waypoint = it.first()
            val destination = it.last()

            val waypointPoint = Point.fromLngLat(waypoint.lon, waypoint.lat)
            val destinationPoint = Point.fromLngLat(destination.lon, destination.lat)

            replayLocationProvider.changePosition(
                waypointPoint,
                waypoint.bearing,
                listOf(waypointPoint),
            )

            addDestinationIcon(destinationPoint)
            drawRouteBorder(style, it)
            drawRoute(style, it)
            val points = getPoints(it)
            Log.d("MovingHistory", "Sending ${points.size} points to camera map view after postDelayed")
            
            mapView?.postDelayed({
                zoomToArea(points)
            }, 300)
        }
    }

    /** Xu ly nghiep vu cua ham addDestinationIcon. */
    private fun addDestinationIcon(point: Point) {
        if (pointAnnotationManager == null) {
            pointAnnotationManager = mapView?.annotations?.createPointAnnotationManager()
        }
        val binding = ViewGofaDestinationAnnotationBinding.inflate(layoutInflater)
        val bitmap = binding.root.getBitmap()
        bitmap?.let {
            val options = PointAnnotationOptions()
                .withPoint(point)
                .withIconImage(it)
            pointAnnotationManager?.create(options)
        }
    }

    /** Xu ly nghiep vu cua ham zoomToArea. */
    private fun zoomToArea(
        points: List<Point>,
    ) {
        if (points.isEmpty()) return
        mapView?.post {
            val cameraOptions = mapView?.mapboxMap?.cameraForCoordinates(
                points,
                EdgeInsets(100.0, 60.0, 120.0, 60.0),
                null,
                null
            )
            cameraOptions?.let {
                mapView?.camera?.easeTo(it, MapAnimationOptions.Builder().duration(1000).build())
            }
        }
    }


    /** Xu ly nghiep vu cua ham listenAppEvents. */
    private fun listenAppEvents() {
        _binding?.let {binding ->
            binding.btnPlay.setOnClickListener {
                movingHistoryDetailViewModel.togglePlay()
            }

            binding.btnSpeed.setOnClickListener {
                val bottomSheetChangeSpeed = BottomSheetChangeSpeed(movingHistoryDetailViewModel.speedValue.value ?: 1) {
                    movingHistoryDetailViewModel.setSpeed(it)
                }
                bottomSheetChangeSpeed.show(parentFragmentManager, bottomSheetChangeSpeed.tag)
            }

            binding.slider.addOnChangeListener { _, value, _ ->
                movingHistoryDetailViewModel.onProgressChanged(value)
            }

            binding.slider.addOnSliderTouchListener(object: Slider.OnSliderTouchListener {
                /** Xu ly nghiep vu cua ham onStartTrackingTouch. */
                override fun onStartTrackingTouch(slider: Slider) {
                    movingHistoryDetailViewModel.stopTimer()
                }

                /** Xu ly nghiep vu cua ham onStopTrackingTouch. */
                override fun onStopTrackingTouch(slider: Slider) {
                    if (movingHistoryDetailViewModel.isPlay.value == true) {
                        movingHistoryDetailViewModel.togglePlay(true)
                    }
                }
            })
        }
    }

    @SuppressLint("SetTextI18n")
    /** Xu ly nghiep vu cua ham listenLiveData. */
    private fun listenLiveData() {
        // Observe Map Style and Theme
        appSettingViewModel.mapStyleURLStr.observe(viewLifecycleOwner) { styleUrl ->
            Log.d("MovingHistory", "Map Style loaded: $styleUrl. Now executing map load style")
            mapView?.mapboxMap?.loadStyle(styleUrl) { style ->
                Log.d("MovingHistory", "Executing drawTrackingHistory...")
                drawTrackingHistory(style)
                updateMapStyle(style)
            }
        }

        appSettingViewModel.isDarkMode.observe(viewLifecycleOwner) { isDark ->
            mapView?.mapboxMap?.style?.let { style ->
                updateMapStyle(style)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    movingHistoryDetailViewModel.isPlay.collect {
                        _binding?.let { binding ->
                            if (it) {
                                binding.btnPlay.setImageResource(R.drawable.ic_play)
                            } else {
                                binding.btnPlay.setImageResource(R.drawable.ic_pause)
                            }
                        }
                    }
                }
                launch {
                    movingHistoryDetailViewModel.speedValue.collect {
                        _binding?.let { binding ->
                            binding.btnSpeed.text = "${it}X"
                        }
                    }
                }
                launch {
                    movingHistoryDetailViewModel.progressValue.collect {
                        _binding?.let { binding ->
                            binding.slider.value = it
                        }
                    }
                }
                launch {
                    movingHistoryDetailViewModel.destinationName.collect {
                        _binding?.let { binding ->
                            binding.appBar.setTitle(it)
                            binding.txtDestination.text = it
                        }
                    }
                }
                launch {
                    movingHistoryDetailViewModel.timeString.collect {
                        _binding?.let { binding ->
                            binding.tvTime.text = it
                        }
                    }
                }
                launch {
                    movingHistoryDetailViewModel.waypointName.collect {
                        _binding?.let { binding ->
                            binding.txtWaypoint.text = it
                        }
                    }
                }
                launch {
                    movingHistoryDetailViewModel.distance.collect {
                        Log.d("MovingHistory", "UI Collector updating distance button text to: $it")
                        _binding?.btnDistance?.setTitle(it)
                    }
                }
                launch {
                    movingHistoryDetailViewModel.duration.collect {
                        _binding?.btnDuration?.setTitle(it)
                    }
                }
                launch {
                    movingHistoryDetailViewModel.averageSpeed.collect {
                        _binding?.btnAverageSpeed?.setTitle("$it")
                    }
                }
                launch {
                    movingHistoryDetailViewModel.overSpeed.collect {
                        _binding?.btnOverSpeed?.setTitle("$it")
                    }
                }
                launch {
                    movingHistoryDetailViewModel.currentLocation.collect {
                        if(it.latitude != 0.0) {
                            replayLocationProvider.changePosition(
                                it,
                                listOf(it),
                                transitionOptions,
                                transitionOptions
                            )
                        }
                    }
                }
            }
        }
    }

    /** Xu ly nghiep vu cua ham updateMapStyle. */
    private fun updateMapStyle(style: Style) {
        val isDark = appSettingViewModel.isDarkMode.value ?: false
        val preset = if (isDark) "night" else "day"
        val styleImportId = style.getStyleImports().firstOrNull()?.id
        styleImportId?.let {
            style.setStyleImportConfigProperty(it, "lightPreset", com.mapbox.bindgen.Value.valueOf(preset))
        }
    }

    /** Xu ly nghiep vu cua ham onDestroyView. */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /** Xu ly nghiep vu cua ham getPoints. */
    private fun getPoints(trackingInfo: ArrayList<TrackingHistoryInformation>): List<Point> {
        return trackingInfo.map {
            Point.fromLngLat(it.lon, it.lat)
        }.toList()
    }

    /** Xu ly nghiep vu cua ham updateMapSourceFromFeatureCollection. */
    private fun updateMapSourceFromFeatureCollection(
        style: Style,
        collection: FeatureCollection,
        sourceId: String,
    ) {
        val source = style.getSourceAs<com.mapbox.maps.extension.style.sources.generated.GeoJsonSource>(sourceId)
        if (source != null) {
            source.featureCollection(collection)
        } else {
            geoJsonSource(sourceId) {
                this.maxzoom(16)
            }.featureCollection(collection).bindTo(style)
        }
    }

    @SuppressLint("IncorrectNumberOfArgumentsInExpression")
    /** Xu ly nghiep vu cua ham drawRouteBorder. */
    private fun drawRouteBorder(style: Style, trackingInfo: ArrayList<TrackingHistoryInformation>) {
        val routeCoordinates: List<Point> = getPoints(trackingInfo)
        val lineString: LineString = LineString.fromLngLats(routeCoordinates)
        val feature: Feature = Feature.fromGeometry(lineString)

        val featureCollection: FeatureCollection = FeatureCollection.fromFeature(feature)
        val sourceId = "line-source-border"
        val layerId = "layer-route-border"

        updateMapSourceFromFeatureCollection(style, featureCollection, sourceId)

        if (!style.styleLayerExists(layerId)) {
            val scale = 1.5
            val lineLayer =
                LineLayer(layerId, sourceId)
                    .lineCap(LineCap.ROUND)
                    .lineJoin(LineJoin.ROUND)
                    .lineColor(AppColor.borderRoute)
                    .lineEmissiveStrength(1.0)
                    .lineWidth(
                        Expression.interpolate {
                            exponential(1.5)
                            zoom()
                            stop {
                                literal(4)
                                literal(3 * scale)
                            }
                            stop {
                                literal(10)
                                literal(4 * scale)
                            }
                            stop {
                                literal(13)
                                literal(6 * scale)
                            }
                            stop {
                                literal(16)
                                literal(10 * scale)
                            }
                            stop {
                                literal(19)
                                literal(14 * scale)
                            }
                            stop {
                                literal(22)
                                literal(18 * scale)
                            }
                        }
                    )
            style.addLayer(lineLayer)
        } else {
            val lineLayer = style.getLayerAs<LineLayer>(layerId)
            lineLayer?.lineColor(AppColor.borderRoute)
        }
    }

    @SuppressLint("IncorrectNumberOfArgumentsInExpression")
    /** Xu ly nghiep vu cua ham drawRoute. */
    private fun drawRoute(style: Style, trackingInfo: ArrayList<TrackingHistoryInformation>) {
        val routeCoordinates: List<Point> = getPoints(trackingInfo)
        val lineString: LineString = LineString.fromLngLats(routeCoordinates)
        val feature: Feature = Feature.fromGeometry(lineString)

        val featureCollection: FeatureCollection = FeatureCollection.fromFeature(feature)
        val sourceId = "line-source"
        val layerId = "layer-route"

        updateMapSourceFromFeatureCollection(style, featureCollection, sourceId)

        if (!style.styleLayerExists(layerId)) {
            val scale = 1.0
            val lineLayer =
                LineLayer(layerId, sourceId)
                    .lineCap(LineCap.ROUND)
                    .lineJoin(LineJoin.ROUND)
                    .lineColor(AppColor.defaultRouteColor)
                    .lineEmissiveStrength(1.0)
                    .lineWidth(
                        Expression.interpolate {
                            exponential(1.5)
                            zoom()
                            stop {
                                literal(4)
                                literal(3 * scale)
                            }
                            stop {
                                literal(10)
                                literal(4 * scale)
                            }
                            stop {
                                literal(13)
                                literal(6 * scale)
                            }
                            stop {
                                literal(16)
                                literal(10 * scale)
                            }
                            stop {
                                literal(19)
                                literal(14 * scale)
                            }
                            stop {
                                literal(22)
                                literal(18 * scale)
                            }
                        }
                    )
            style.addLayer(lineLayer)
        } else {
            val lineLayer = style.getLayerAs<LineLayer>(layerId)
            lineLayer?.lineColor(AppColor.defaultRouteColor)
        }
    }

    /** Xu ly nghiep vu cua ham onDestroy. */
    override fun onDestroy() {
        super.onDestroy()
        movingHistoryDetailViewModel.stopTimer()
    }
}
