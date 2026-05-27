package com.n3t.mobile.ui.map.widget

import android.app.Dialog
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.n3t.mobile.R
import com.n3t.mobile.data.datasources.local.AppStore
import com.n3t.mobile.data.model.common.MapStyleURL
import com.n3t.mobile.data.model.common.ThemeMode
import com.n3t.mobile.data.model.common.getTitleResource
import com.n3t.mobile.data.model.map.MapType
import com.n3t.mobile.databinding.BottomSheetChooseMapTypeBinding
import com.n3t.mobile.ui.map.adapter.MapOption
import com.n3t.mobile.ui.map.adapter.MapTypeAdapter
import com.n3t.mobile.utils.extensions.getThemeColor
import com.n3t.mobile.view_model.setting.AppSettingViewModel
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import kotlin.getValue

/** Mo ta vai tro cua ChooseMapTypeFragment trong module hien tai. */
class ChooseMapTypeFragment: BottomSheetDialogFragment() {
    private val appSettingViewModel by inject<AppSettingViewModel>()
    private val appStore by inject<AppStore>()
    private var _binding: BottomSheetChooseMapTypeBinding? = null
    private val binding get() = _binding!!

    private var mapTypeAdapter: MapTypeAdapter? = null
    private var mapThemeAdapter: MapTypeAdapter? = null

    private var currentMapTypes = listOf<MapOption>()
    private var currentMapThemes = listOf<MapOption>()

    /** Xu ly nghiep vu cua ham onCreateView. */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetChooseMapTypeBinding.inflate(inflater, container, false)
        return binding.root
    }

    /** Xu ly nghiep vu cua ham onCreateDialog. */
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.behavior.skipCollapsed = true
        dialog.behavior.isDraggable = false
        isCancelable = true
        return dialog
    }

    /** Xu ly nghiep vu cua ham onViewCreated. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpUI()
    }

    /** Xu ly nghiep vu cua ham setUpUI. */
    private fun setUpUI() {
        binding.btnClose.setOnClickListener { dismiss() }

        setUpMapTypes()
        setUpMapTheme()
    }

    /** Xu ly nghiep vu cua ham setUpMapTypes. */
    private fun setUpMapTypes() {
        currentMapTypes = listOf(
//            MapOption(R.drawable.type_map4d, "4D", appStore.getMapType() == MapType.MAP_4D),
            MapOption(R.drawable.type_map3d, "3D", appStore.getMapType() == MapType.MAP_3D),
            MapOption(
                R.drawable.type_satellite, "Vệ tinh", appStore.getMapType() == MapType.SATELLITE
            )
        )
        mapTypeAdapter = MapTypeAdapter { selected ->
            val newList = currentMapTypes.map {
                it.copy(isSelected = it.title == selected.title)
            }
            currentMapTypes = newList
            mapTypeAdapter?.submitList(newList) // ListAdapter tự động cập nhật

            when (selected.title) {
                "3D" -> {
                    if (appStore.getMapType() != MapType.MAP_3D) {
                        appSettingViewModel.setMapStyleURL(MapStyleURL.DEFAULT)
                        appSettingViewModel.updateMapType(MapType.MAP_3D)
                    }
                }

                "Vệ tinh" -> {
                    if (appStore.getMapType() != MapType.SATELLITE) {
                        appSettingViewModel.setMapStyleURL(MapStyleURL.SATELLITE)
                        appSettingViewModel.updateMapType(MapType.SATELLITE)
                    }

                }
            }
        }
        binding.listMapType.apply {
            adapter = mapTypeAdapter
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            (itemAnimator as? DefaultItemAnimator)?.supportsChangeAnimations = false
        }
        mapTypeAdapter?.submitList(currentMapTypes)
    }

    /** Xu ly nghiep vu cua ham setUpMapTheme. */
    private fun setUpMapTheme() {
        currentMapThemes = listOf(
            MapOption(R.drawable.theme_light, "Sáng", appStore.getTheme() == ThemeMode.LIGHT),
            MapOption(R.drawable.theme_dark, "Tối", appStore.getTheme() == ThemeMode.DARK),
            MapOption(R.drawable.theme_system, "Hệ thống", appStore.getTheme() == ThemeMode.SYSTEM)
        )
        mapThemeAdapter = MapTypeAdapter {selected ->
            val newList = currentMapThemes.map {
                it.copy(isSelected = it.title == selected.title)
            }
            currentMapThemes = newList
            mapThemeAdapter?.submitList(newList)
            when (selected.title) {
                "Sáng" -> appSettingViewModel.setThemeMode(ThemeMode.LIGHT)
                "Tối" -> appSettingViewModel.setThemeMode(ThemeMode.DARK)
                "Hệ thống" -> appSettingViewModel.setThemeMode(ThemeMode.SYSTEM)
            }
        }
        binding.listMapTheme.apply {
            adapter = mapThemeAdapter
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            (itemAnimator as? DefaultItemAnimator)?.supportsChangeAnimations = false
        }
        mapThemeAdapter?.submitList(currentMapThemes)
    }

    /** Xu ly nghiep vu cua ham onDestroyView. */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    /** Xu ly nghiep vu cua ham onConfigurationChanged. */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        setUpUI()
        updateThemeColors()
    }

    /** Xu ly nghiep vu cua ham updateThemeColors. */
    private fun updateThemeColors() {
        val context = requireContext()
        val colorSurface = context.getThemeColor(com.google.android.material.R.attr.colorSurface)
        val colorOnSurface =
            context.getThemeColor(com.google.android.material.R.attr.colorOnSurface)
        val colorOutline =
            context.getThemeColor(com.google.android.material.R.attr.colorOutlineVariant)

        binding.apply {
            root.setBackgroundColor(colorSurface)

            tvTitle1.setTextColor(colorOnSurface)
            tvTitle2.setTextColor(colorOnSurface)

            btnClose.iconTint = android.content.res.ColorStateList.valueOf(colorOnSurface)
            btnClose.strokeColor = android.content.res.ColorStateList.valueOf(colorOutline)

            divider1.setBackgroundColor(colorOutline)
            divider2.setBackgroundColor(colorOutline)

            (listMapType.adapter as? RecyclerView.Adapter)?.notifyDataSetChanged()
            (listMapTheme.adapter as? RecyclerView.Adapter)?.notifyDataSetChanged()
        }
    }
}