package com.n3t.mobile.ui.moving_history

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.n3t.mobile.R
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import com.n3t.mobile.databinding.FragmentMovingHistoryBinding
import com.n3t.mobile.ui.moving_history.adapter.DayItemAdapter
import com.n3t.mobile.ui.moving_history.adapter.MovingHistoryDetailAdapter
import com.n3t.mobile.utils.TimeUtils
import com.n3t.mobile.view_model.moving_history.MoveHistoryListenViewModel
import com.n3t.mobile.view_model.moving_history.MovingHistoryDetailViewModel
import com.n3t.mobile.view_model.moving_history.MovingHistoryViewModel
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import org.koin.android.ext.android.inject
import org.koin.android.ext.android.inject

/** Mo ta vai tro cua MovingHistoryFragment trong module hien tai. */
class MovingHistoryFragment : Fragment() {
    private val movingHistoryViewModel by inject<MovingHistoryViewModel>()
    private val movingHistoryDetailViewModel: MovingHistoryDetailViewModel by inject()
    private val moveHistoryListenViewModel by inject<MoveHistoryListenViewModel>()
    private var _binding: FragmentMovingHistoryBinding? = null
    private lateinit var adapterDayItems: DayItemAdapter


    /** Xu ly nghiep vu cua ham onCreateView. */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMovingHistoryBinding.inflate(inflater, container, false)

        return _binding?.root
    }

    /** Xu ly nghiep vu cua ham onViewCreated. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val date = movingHistoryViewModel.dateSelected.value ?: System.currentTimeMillis()
        movingHistoryViewModel.getTrackingHistory(date)
        setupUI()
        listenAppEvent()
        listenLiveData()
    }

    /** Xu ly nghiep vu cua ham setupUI. */
    private fun setupUI() {
        val handler = Handler(Looper.getMainLooper())
        handler.postDelayed(Runnable {
            moveHistoryListenViewModel.isClick.value = true

        }, 500)
        adapterDayItems = DayItemAdapter(movingHistoryViewModel)
        _binding?.let {
            it.rvDayItems.adapter = adapterDayItems
        }
    }

    /** Xu ly nghiep vu cua ham listenLiveData. */
    private fun listenLiveData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    movingHistoryViewModel.dateSelected.collect { date ->
                        adapterDayItems = DayItemAdapter(movingHistoryViewModel)
                        _binding?.let {
                            it.rvDayItems.adapter = adapterDayItems
                            it.layoutMovingHistory.tvDay.text = TimeUtils.timestampToDay(date / 1000) + ", "
                            it.layoutMovingHistory.tvDate.text = TimeUtils.timestampToDayString(date / 1000)
                        }
                    }
                }

                launch {
                    movingHistoryViewModel.isLoading.collect { isLoading ->
                        _binding?.let { binding ->
                            if (isLoading) {
                                binding.layoutMovingHistory.prgLoadingMovingHistory.visibility = View.VISIBLE
                                binding.layoutMovingHistory.rycMovingHistory.visibility = View.GONE
                                binding.layoutMovingHistory.layoutNoHistory.root.visibility = View.GONE
                                return@let
                            }

                            if (movingHistoryViewModel.trackingInformation.value.isNotEmpty()) {
                                binding.layoutMovingHistory.prgLoadingMovingHistory.visibility = View.GONE
                                binding.layoutMovingHistory.rycMovingHistory.visibility = View.VISIBLE
                                binding.layoutMovingHistory.layoutNoHistory.root.visibility = View.GONE
                            } else {
                                binding.layoutMovingHistory.prgLoadingMovingHistory.visibility = View.GONE
                                binding.layoutMovingHistory.rycMovingHistory.visibility = View.GONE
                                binding.layoutMovingHistory.layoutNoHistory.root.visibility = View.VISIBLE
                            }
                        }
                    }
                }

                launch {
                    movingHistoryViewModel.trackingInformation.collect { trackingInfo ->
                        val adapter = MovingHistoryDetailAdapter(
                            trackingInfo
                        ) { tracking ->
                            Log.d("MovingHistory", "Item clicked! Navigating with tracking size: ${tracking.size}")
                            movingHistoryDetailViewModel.setHistoryInformation(tracking)
                            findNavController().navigate(R.id.action_moveHistoryFragment_to_moveHistoryDetailFragment)
                        }
                        _binding?.layoutMovingHistory?.rycMovingHistory?.adapter = adapter

                        val isLoading = movingHistoryViewModel.isLoading.value
                        if (isLoading) {
                            return@collect
                        }

                        if (trackingInfo.isEmpty()) {
                            _binding?.let { binding ->
                                binding.layoutMovingHistory.rycMovingHistory.visibility = View.GONE
                                binding.layoutMovingHistory.layoutNoHistory.root.visibility = View.VISIBLE
                            }
                        } else {
                            _binding?.let { binding ->
                                binding.layoutMovingHistory.rycMovingHistory.visibility = View.VISIBLE
                                binding.layoutMovingHistory.layoutNoHistory.root.visibility = View.GONE
                            }
                        }
                    }
                }
            }
        }
    }

    /** Xu ly nghiep vu cua ham listenAppEvent. */
    private fun listenAppEvent() {
        _binding?.let { binding ->
            binding.btnBack.setOnClickListener {
                (context as Activity)?.onBackPressed()
            }

            binding.btnCalendar.setOnClickListener {
                val datePicker = MaterialDatePicker.Builder.datePicker()
                    .setSelection(
                        movingHistoryViewModel.dateSelected.value ?: System.currentTimeMillis()
                    )
                    .setCalendarConstraints(
                        CalendarConstraints.Builder()
                            .setValidator(DateValidatorPointBackward.now())
                            .build()
                    ).build()

                datePicker.addOnPositiveButtonClickListener { selection ->
                    movingHistoryViewModel.setDateSelected(selection)
                }
                datePicker.show(childFragmentManager, "datePicker")
            }
        }
    }
}
