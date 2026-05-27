package com.n3t.mobile.core.widgets.pin_view

import android.animation.ValueAnimator
import android.animation.ValueAnimator.AnimatorUpdateListener
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.*
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.text.InputFilter
import android.text.InputFilter.LengthFilter
import android.text.TextPaint
import android.text.TextUtils
import android.text.method.MovementMethod
import android.util.AttributeSet
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.view.animation.DecelerateInterpolator
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.Px
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import com.n3t.mobile.R
import kotlin.math.abs
import kotlin.math.roundToInt

/** Mo ta vai tro cua PinView trong module hien tai. */
class PinView @JvmOverloads constructor(
	context: Context,
	attrs: AttributeSet? = null,
	defStyleAttr: Int = R.attr.pinViewStyle,
) :
	AppCompatEditText(context, attrs, defStyleAttr) {
	private val mViewType: Int
	private var mPinItemCount: Int
	private var mPinItemWidth: Int
	private var mPinItemHeight: Int
	private var mPinItemRadius: Int
	private var mPinItemSpacing: Int
	private val mPaint: Paint
	private val mAnimatorTextPaint: TextPaint = TextPaint()

	/**
	 * Gets the line colors for the different states (normal, selected, focused) of the PinView.
	 *
	 * @attr ref R.styleable#PinView_lineColor
	 * @see .setLineColor
	 * @see .setLineColor
	 */
	var lineColors: ColorStateList?
		private set

	/**
	 *
	 * Return the current color selected for normal line.
	 *
	 * @return Returns the current item's line color.
	 */
	@get:ColorInt
	var currentLineColor = Color.BLACK
		private set
	private var mLineWidth: Int
	private val mTextRect = Rect()
	private val mItemBorderRect = RectF()
	private val mItemLineRect = RectF()
	private val mPath = Path()
	private val mItemCenterPoint = PointF()
	private var mDefaultAddAnimator: ValueAnimator? = null
	private var isAnimationEnable = false
	private var isPasswordHidden: Boolean
	private var mBlink: Blink? = null
	private var isCursorVisible: Boolean
	private var drawCursor = false
	private var mCursorHeight = 0f
	private var mCursorWidth: Int
	private var mCursorColor: Int
	private var mItemBackgroundResource = 0
	private var mItemBackground: Drawable?
	private var mHideLineWhenFilled: Boolean
	private var mTransformed: String? = null

	init {
		val res = resources
		mPaint = Paint(Paint.ANTI_ALIAS_FLAG)
		mPaint.style = Paint.Style.STROKE
		mAnimatorTextPaint!!.set(paint)
		val theme = context.theme
		val a = theme.obtainStyledAttributes(attrs, R.styleable.PinView, defStyleAttr, 0)
		mViewType = a.getInt(R.styleable.PinView_viewType, VIEW_TYPE_RECTANGLE)
		mPinItemCount = a.getInt(R.styleable.PinView_itemCount, DEFAULT_COUNT)
		mPinItemHeight = a.getDimension(
			R.styleable.PinView_itemHeight,
			res.getDimensionPixelSize(R.dimen.pv_pin_view_item_size).toFloat()
		).toInt()
		mPinItemWidth = a.getDimension(
			R.styleable.PinView_itemWidth,
			res.getDimensionPixelSize(R.dimen.pv_pin_view_item_size).toFloat()
		).toInt()
		mPinItemSpacing = a.getDimensionPixelSize(
			R.styleable.PinView_itemSpacing,
			res.getDimensionPixelSize(R.dimen.pv_pin_view_item_spacing)
		)
		mPinItemRadius = a.getDimension(R.styleable.PinView_itemRadius, 0f).toInt()
		mLineWidth = a.getDimension(
			R.styleable.PinView_lineWidth,
			res.getDimensionPixelSize(R.dimen.pv_pin_view_item_line_width).toFloat()
		).toInt()
		lineColors = a.getColorStateList(R.styleable.PinView_lineColor)
		isCursorVisible = a.getBoolean(R.styleable.PinView_android_cursorVisible, true)
		mCursorColor = a.getColor(R.styleable.PinView_cursorColor, currentTextColor)
		mCursorWidth = a.getDimensionPixelSize(
			R.styleable.PinView_cursorWidth,
			res.getDimensionPixelSize(R.dimen.pv_pin_view_cursor_width)
		)
		mItemBackground = a.getDrawable(R.styleable.PinView_android_itemBackground)
		mHideLineWhenFilled = a.getBoolean(R.styleable.PinView_hideLineWhenFilled, false)
		a.recycle()
		if (lineColors != null) {
			currentLineColor = lineColors!!.defaultColor
		}
		updateCursorHeight()
		checkItemRadius()
		setMaxLength(mPinItemCount)
		mPaint.strokeWidth = mLineWidth.toFloat()
		setupAnimator()
		transformationMethod = null
		disableSelectionMenu()

		// preserve the legacy behavior: isPasswordHidden controlled by inputType
		isPasswordHidden = false
	}

	// preserve the legacy behavior: isPasswordHidden controlled by inputType
	/** Xu ly nghiep vu cua ham setInputType. */
	override fun setInputType(type: Int) {
		super.setInputType(type)
		isPasswordHidden = false
	}

	/**
	 * new behavior: reveal or hide the pins programmatically
	 *
	 * @param hidden True to hide, false to reveal the text
	 */
	fun setPasswordHidden(hidden: Boolean) {
		isPasswordHidden = hidden
		requestLayout()
	}

	/**
	 * new behavior: reveal or hide the pins programmatically
	 *
	 * @returns True if the pins are currently hidden
	 */
	fun isPasswordHidden(): Boolean {
		return isPasswordHidden
	}

	/** Xu ly nghiep vu cua ham setTypeface. */
	override fun setTypeface(tf: Typeface?) {
		super.setTypeface(tf)
		mAnimatorTextPaint?.set(paint)
	}

	/** Xu ly nghiep vu cua ham setMaxLength. */
	private fun setMaxLength(maxLength: Int) {
		filters = if (maxLength >= 0) {
			arrayOf<InputFilter>(LengthFilter(maxLength))
		} else {
			NO_FILTERS
		}
	}

	/** Xu ly nghiep vu cua ham setupAnimator. */
	private fun setupAnimator() {
		mDefaultAddAnimator = ValueAnimator.ofFloat(0.5f, 1f)
		mDefaultAddAnimator?.duration = 150
		mDefaultAddAnimator?.interpolator = DecelerateInterpolator()
		mDefaultAddAnimator?.addUpdateListener(AnimatorUpdateListener { animation ->
			val scale = animation.animatedValue as Float
			val alpha = (255 * scale).toInt()
			mAnimatorTextPaint!!.textSize = textSize * scale
			mAnimatorTextPaint.alpha = alpha
			postInvalidate()
		})
	}

	/** Xu ly nghiep vu cua ham checkItemRadius. */
	private fun checkItemRadius() {
		if (mViewType == VIEW_TYPE_LINE) {
			val halfOfLineWidth = mLineWidth.toFloat() / 2
			require(mPinItemRadius <= halfOfLineWidth) { "The itemRadius can not be greater than lineWidth when viewType is line" }
		} else if (mViewType == VIEW_TYPE_RECTANGLE) {
			val halfOfItemWidth = mPinItemWidth.toFloat() / 2
			require(mPinItemRadius <= halfOfItemWidth) { "The itemRadius can not be greater than itemWidth" }
		}
	}

	/** Xu ly nghiep vu cua ham onMeasure. */
	override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
		val widthMode = MeasureSpec.getMode(widthMeasureSpec)
		val heightMode = MeasureSpec.getMode(heightMeasureSpec)
		val widthSize = MeasureSpec.getSize(widthMeasureSpec)
		val heightSize = MeasureSpec.getSize(heightMeasureSpec)
		var width: Int
		val height: Int
		val boxHeight = mPinItemHeight
		if (widthMode == MeasureSpec.EXACTLY) {
			// Parent has told us how big to be. So be it.
			width = widthSize
		} else {
			val boxesWidth = (mPinItemCount - 1) * mPinItemSpacing + mPinItemCount * mPinItemWidth
			width = boxesWidth + ViewCompat.getPaddingEnd(this) + ViewCompat.getPaddingStart(this)
			if (mPinItemSpacing == 0) {
				width -= (mPinItemCount - 1) * mLineWidth
			}
		}
		height = if (heightMode == MeasureSpec.EXACTLY) {
			// Parent has told us how big to be. So be it.
			heightSize
		} else {
			boxHeight + paddingTop + paddingBottom
		}
		setMeasuredDimension(width, height)
	}

	/** Xu ly nghiep vu cua ham onTextChanged. */
	override fun onTextChanged(
		text: CharSequence,
		start: Int,
		lengthBefore: Int,
		lengthAfter: Int,
	) {
		if (start != text.length) {
			moveSelectionToEnd()
		}
		makeBlink()
		if (isAnimationEnable) {
			val isAdd = lengthAfter - lengthBefore > 0
			if (isAdd) {
				if (mDefaultAddAnimator != null) {
					mDefaultAddAnimator!!.end()
					mDefaultAddAnimator!!.start()
				}
			}
		}
		val transformation = transformationMethod
		mTransformed =
			transformation?.getTransformation(getText(), this)?.toString() ?: getText().toString()
	}

	/** Xu ly nghiep vu cua ham onFocusChanged. */
	override fun onFocusChanged(focused: Boolean, direction: Int, previouslyFocusedRect: Rect?) {
		super.onFocusChanged(focused, direction, previouslyFocusedRect)
		if (focused) {
			moveSelectionToEnd()
			makeBlink()
		}
	}

	/** Xu ly nghiep vu cua ham onSelectionChanged. */
	override fun onSelectionChanged(selStart: Int, selEnd: Int) {
		super.onSelectionChanged(selStart, selEnd)
		if (selEnd != text!!.length) {
			moveSelectionToEnd()
		}
	}

	/** Xu ly nghiep vu cua ham moveSelectionToEnd. */
	private fun moveSelectionToEnd() {
		setSelection(text!!.length)
	}

	/** Xu ly nghiep vu cua ham drawableStateChanged. */
	override fun drawableStateChanged() {
		super.drawableStateChanged()
		if (lineColors == null || lineColors!!.isStateful) {
			updateColors()
		}
	}

	/** Xu ly nghiep vu cua ham onDraw. */
	override fun onDraw(canvas: Canvas) {
		canvas.save()
		updatePaints()
		drawPinView(canvas)
		canvas.restore()
	}

	/** Xu ly nghiep vu cua ham updatePaints. */
	private fun updatePaints() {
		mPaint.color = currentLineColor
		mPaint.style = Paint.Style.STROKE
		mPaint.strokeWidth = mLineWidth.toFloat()
		paint.color = currentTextColor
	}

	/** Xu ly nghiep vu cua ham drawPinView. */
	private fun drawPinView(canvas: Canvas) {
		val highlightIdx = text!!.length
		for (i in 0 until mPinItemCount) {
			val highlight = isFocused && highlightIdx == i
			mPaint.color =
				if (highlight) getLineColorForState(*HIGHLIGHT_STATES) else currentLineColor
			updateItemRectF(i)
			updateCenterPoint()
			canvas.save()
			if (mViewType == VIEW_TYPE_RECTANGLE) {
				updatePinBoxPath(i)
				canvas.clipPath(mPath)
			}
			drawItemBackground(canvas, highlight)
			canvas.restore()
			if (highlight) {
				drawCursor(canvas)
			}
			if (mViewType == VIEW_TYPE_RECTANGLE) {
				drawPinBox(canvas, i)
			} else if (mViewType == VIEW_TYPE_LINE) {
				drawPinLine(canvas, i)
			}
			if (DBG) {
				drawAnchorLine(canvas)
			}
			if (mTransformed!!.length > i) {
				if (transformationMethod == null && isPasswordHidden) {
					drawCircle(canvas, i)
				} else {
					drawText(canvas, i)
				}
			} else if (!TextUtils.isEmpty(hint) && hint.length == mPinItemCount) {
				drawHint(canvas, i)
			}
		}

		// highlight the next item
		if (isFocused && text!!.length != mPinItemCount && mViewType == VIEW_TYPE_RECTANGLE) {
			val index = text!!.length
			updateItemRectF(index)
			updateCenterPoint()
			updatePinBoxPath(index)
			mPaint.color = getLineColorForState(*HIGHLIGHT_STATES)
			drawPinBox(canvas, index)
		}
	}

	/** Xu ly nghiep vu cua ham getLineColorForState. */
	private fun getLineColorForState(vararg states: Int): Int {
		return if (lineColors != null) lineColors!!.getColorForState(
			states,
			currentLineColor
		) else currentLineColor
	}

	/** Xu ly nghiep vu cua ham drawItemBackground. */
	private fun drawItemBackground(canvas: Canvas, highlight: Boolean) {
		if (mItemBackground == null) {
			return
		}
		val delta = mLineWidth.toFloat() / 2
		val left = (mItemBorderRect.left - delta).roundToInt()
		val top = (mItemBorderRect.top - delta).roundToInt()
		val right = (mItemBorderRect.right + delta).roundToInt()
		val bottom = (mItemBorderRect.bottom + delta).roundToInt()
		mItemBackground!!.setBounds(left, top, right, bottom)
		mItemBackground!!.state = if (highlight) HIGHLIGHT_STATES else drawableState
		mItemBackground!!.draw(canvas)
	}

	/** Xu ly nghiep vu cua ham updatePinBoxPath. */
	private fun updatePinBoxPath(i: Int) {
		var drawRightCorner = false
		var drawLeftCorner = false
		if (mPinItemSpacing != 0) {
			drawRightCorner = true
			drawLeftCorner = drawRightCorner
		} else {
			if (i == 0 && i != mPinItemCount - 1) {
				drawLeftCorner = true
			}
			if (i == mPinItemCount - 1 && i != 0) {
				drawRightCorner = true
			}
		}
		updateRoundRectPath(
			mItemBorderRect,
			mPinItemRadius.toFloat(),
			mPinItemRadius.toFloat(),
			drawLeftCorner,
			drawRightCorner
		)
	}

	/** Xu ly nghiep vu cua ham drawPinBox. */
	private fun drawPinBox(canvas: Canvas, i: Int) {
		if (mHideLineWhenFilled && i < text!!.length) {
			return
		}
		canvas.drawPath(mPath, mPaint)
	}

	/** Xu ly nghiep vu cua ham drawPinLine. */
	private fun drawPinLine(canvas: Canvas, i: Int) {
		if (mHideLineWhenFilled && i < text!!.length) {
			return
		}
		var l: Boolean
		var r: Boolean
		r = true
		l = r
		if (mPinItemSpacing == 0 && mPinItemCount > 1) {
			if (i == 0) {
				// draw only left round
				r = false
			} else if (i == mPinItemCount - 1) {
				// draw only right round
				l = false
			} else {
				// draw rect
				r = false
				l = r
			}
		}
		mPaint.style = Paint.Style.FILL
		mPaint.strokeWidth = mLineWidth.toFloat() / 10
		val halfLineWidth = mLineWidth.toFloat() / 2
		mItemLineRect[mItemBorderRect.left - halfLineWidth, mItemBorderRect.bottom - halfLineWidth, mItemBorderRect.right + halfLineWidth] =
			mItemBorderRect.bottom + halfLineWidth
		updateRoundRectPath(mItemLineRect, mPinItemRadius.toFloat(), mPinItemRadius.toFloat(), l, r)
		canvas.drawPath(mPath, mPaint)
	}

	/** Xu ly nghiep vu cua ham drawCursor. */
	private fun drawCursor(canvas: Canvas) {
		if (drawCursor) {
			val cx = mItemCenterPoint.x
			val cy = mItemCenterPoint.y
			val y = cy - mCursorHeight / 2
			val color = mPaint.color
			val width = mPaint.strokeWidth
			mPaint.color = mCursorColor
			mPaint.strokeWidth = mCursorWidth.toFloat()
			canvas.drawLine(cx, y, cx, y + mCursorHeight, mPaint)
			mPaint.color = color
			mPaint.strokeWidth = width
		}
	}

	/** Xu ly nghiep vu cua ham updateRoundRectPath. */
	private fun updateRoundRectPath(rectF: RectF, rx: Float, ry: Float, l: Boolean, r: Boolean) {
		updateRoundRectPath(rectF, rx, ry, l, r, r, l)
	}

	/** Xu ly nghiep vu cua ham updateRoundRectPath. */
	private fun updateRoundRectPath(
		rectF: RectF, rx: Float, ry: Float,
		tl: Boolean, tr: Boolean, br: Boolean, bl: Boolean,
	) {
		mPath.reset()
		val l = rectF.left
		val t = rectF.top
		val r = rectF.right
		val b = rectF.bottom
		val w = r - l
		val h = b - t
		val lw = w - 2 * rx // line width
		val lh = h - 2 * ry // line height
		mPath.moveTo(l, t + ry)
		if (tl) {
			mPath.rQuadTo(0f, -ry, rx, -ry) // top-left corner
		} else {
			mPath.rLineTo(0f, -ry)
			mPath.rLineTo(rx, 0f)
		}
		mPath.rLineTo(lw, 0f)
		if (tr) {
			mPath.rQuadTo(rx, 0f, rx, ry) // top-right corner
		} else {
			mPath.rLineTo(rx, 0f)
			mPath.rLineTo(0f, ry)
		}
		mPath.rLineTo(0f, lh)
		if (br) {
			mPath.rQuadTo(0f, ry, -rx, ry) // bottom-right corner
		} else {
			mPath.rLineTo(0f, ry)
			mPath.rLineTo(-rx, 0f)
		}
		mPath.rLineTo(-lw, 0f)
		if (bl) {
			mPath.rQuadTo(-rx, 0f, -rx, -ry) // bottom-left corner
		} else {
			mPath.rLineTo(-rx, 0f)
			mPath.rLineTo(0f, -ry)
		}
		mPath.rLineTo(0f, -lh)
		mPath.close()
	}

	/** Xu ly nghiep vu cua ham updateItemRectF. */
	private fun updateItemRectF(i: Int) {
		val halfLineWidth = mLineWidth.toFloat() / 2
		var left =
			scrollX + ViewCompat.getPaddingStart(this) + i * (mPinItemSpacing + mPinItemWidth) + halfLineWidth
		if (mPinItemSpacing == 0 && i > 0) {
			left -= mLineWidth * i
		}
		val right = left + mPinItemWidth - mLineWidth
		val top = scrollY + paddingTop + halfLineWidth
		val bottom = top + mPinItemHeight - mLineWidth
		mItemBorderRect[left, top, right] = bottom
	}

	/** Xu ly nghiep vu cua ham drawText. */
	private fun drawText(canvas: Canvas, i: Int) {
		val paint = getPaintByIndex(i)
		// 1, Rect(4, -39, 20, 0)
		// 您, Rect(2, -47, 51, 3)
		// *, Rect(0, -39, 23, -16)
		// =, Rect(4, -26, 26, -10)
		// -, Rect(1, -19, 14, -14)
		// +, Rect(2, -32, 29, -3)
		drawTextAtBox(canvas, paint, mTransformed, i)
	}

	/** Xu ly nghiep vu cua ham drawHint. */
	private fun drawHint(canvas: Canvas, i: Int) {
		val paint = getPaintByIndex(i)
		paint!!.color = currentHintTextColor
		drawTextAtBox(canvas, paint, hint, i)
	}

	/** Xu ly nghiep vu cua ham drawTextAtBox. */
	private fun drawTextAtBox(canvas: Canvas, paint: Paint?, text: CharSequence?, charAt: Int) {
		paint!!.getTextBounds(text.toString(), charAt, charAt + 1, mTextRect)
		val cx = mItemCenterPoint.x
		val cy = mItemCenterPoint.y
		val x = cx - abs(mTextRect.width().toFloat()) / 2 - mTextRect.left
		val y = cy + abs(
			mTextRect.height().toFloat()
		) / 2 - mTextRect.bottom // always center vertical
		canvas.drawText(text!!, charAt, charAt + 1, x, y, paint)
	}

	/** Xu ly nghiep vu cua ham drawCircle. */
	private fun drawCircle(canvas: Canvas, i: Int) {
		val paint = getPaintByIndex(i)
		val cx = mItemCenterPoint.x
		val cy = mItemCenterPoint.y
		canvas.drawCircle(cx, cy, paint!!.textSize / 2, paint)
	}

	/** Xu ly nghiep vu cua ham getPaintByIndex. */
	private fun getPaintByIndex(i: Int): Paint? {
		return if (isAnimationEnable && i == text!!.length - 1) {
			mAnimatorTextPaint!!.color = paint.color
			mAnimatorTextPaint
		} else {
			paint
		}
	}

	/**
	 * For seeing the font position
	 */
	private fun drawAnchorLine(canvas: Canvas) {
		var cx = mItemCenterPoint.x
		var cy = mItemCenterPoint.y
		mPaint.strokeWidth = 1f
		cx -= mPaint.strokeWidth / 2
		cy -= mPaint.strokeWidth / 2
		mPath.reset()
		mPath.moveTo(cx, mItemBorderRect.top)
		mPath.lineTo(cx, mItemBorderRect.top + abs(mItemBorderRect.height()))
		canvas.drawPath(mPath, mPaint)
		mPath.reset()
		mPath.moveTo(mItemBorderRect.left, cy)
		mPath.lineTo(mItemBorderRect.left + abs(mItemBorderRect.width()), cy)
		canvas.drawPath(mPath, mPaint)
		mPath.reset()
		mPaint.strokeWidth = mLineWidth.toFloat()
	}

	/** Xu ly nghiep vu cua ham updateColors. */
	private fun updateColors() {
		var inval = false
		val color: Int = if (lineColors != null) {
			lineColors!!.getColorForState(drawableState, 0)
		} else {
			currentTextColor
		}
		if (color != currentLineColor) {
			currentLineColor = color
			inval = true
		}
		if (inval) {
			invalidate()
		}
	}

	/** Xu ly nghiep vu cua ham updateCenterPoint. */
	private fun updateCenterPoint() {
		val cx = mItemBorderRect.left + abs(mItemBorderRect.width()) / 2
		val cy = mItemBorderRect.top + abs(mItemBorderRect.height()) / 2
		mItemCenterPoint[cx] = cy
	}

	/** Xu ly nghiep vu cua ham getDefaultMovementMethod. */
	override fun getDefaultMovementMethod(): MovementMethod? {
		// we don't need arrow key.
		return DefaultMovementMethod.instance
	}

	/**
	 * Sets the line color for all the states (normal, selected,
	 * focused) to be this color.
	 *
	 * @param color A color value in the form 0xAARRGGBB.
	 * Do not pass a resource ID. To get a color value from a resource ID, call
	 * [getColor][androidx.core.content.ContextCompat.getColor].
	 * @attr ref R.styleable#PinView_lineColor
	 * @see .setLineColor
	 * @see .getLineColors
	 */
	fun setLineColor(@ColorInt color: Int) {
		lineColors = ColorStateList.valueOf(color)
		updateColors()
	}

	/**
	 * Sets the line color.
	 *
	 * @attr ref R.styleable#PinView_lineColor
	 * @see .setLineColor
	 * @see .getLineColors
	 */
	fun setLineColor(colors: ColorStateList?) {
		if (colors == null) {
			throw NullPointerException()
		}
		lineColors = colors
		updateColors()
	}
	/**
	 * @return Returns the width of the item's line.
	 * @see .setLineWidth
	 */
	/**
	 * Sets the line width.
	 *
	 * @attr ref R.styleable#PinView_lineWidth
	 * @see .getLineWidth
	 */
	var lineWidth: Int
		get() = mLineWidth
		set(borderWidth) {
			mLineWidth = borderWidth
			checkItemRadius()
			requestLayout()
		}
	/**
	 * @return Returns the count of items.
	 * @see .setItemCount
	 */
	/**
	 * Sets the count of items.
	 *
	 * @attr ref R.styleable#PinView_itemCount
	 * @see .getItemCount
	 */
	var itemCount: Int
		get() = mPinItemCount
		set(count) {
			mPinItemCount = count
			setMaxLength(count)
			requestLayout()
		}
	/**
	 * @return Returns the radius of square.
	 * @see .setItemRadius
	 */
	/**
	 * Sets the radius of square.
	 *
	 * @attr ref R.styleable#PinView_itemRadius
	 * @see .getItemRadius
	 */
	var itemRadius: Int
		get() = mPinItemRadius
		set(itemRadius) {
			mPinItemRadius = itemRadius
			checkItemRadius()
			requestLayout()
		}
	/**
	 * @return Returns the spacing between two items.
	 * @see .setItemSpacing
	 */
	/**
	 * Specifies extra space between two items.
	 *
	 * @attr ref R.styleable#PinView_itemSpacing
	 * @see .getItemSpacing
	 */
	@get:Px
	var itemSpacing: Int
		get() = mPinItemSpacing
		set(itemSpacing) {
			mPinItemSpacing = itemSpacing
			requestLayout()
		}
	/**
	 * @return Returns the height of item.
	 * @see .setItemHeight
	 */
	/**
	 * Sets the height of item.
	 *
	 * @attr ref R.styleable#PinView_itemHeight
	 * @see .getItemHeight
	 */
	var itemHeight: Int
		get() = mPinItemHeight
		set(itemHeight) {
			mPinItemHeight = itemHeight
			updateCursorHeight()
			requestLayout()
		}
	/**
	 * @return Returns the width of item.
	 * @see .setItemWidth
	 */
	/**
	 * Sets the width of item.
	 *
	 * @attr ref R.styleable#PinView_itemWidth
	 * @see .getItemWidth
	 */
	var itemWidth: Int
		get() = mPinItemWidth
		set(itemWidth) {
			mPinItemWidth = itemWidth
			checkItemRadius()
			requestLayout()
		}

	/**
	 * Specifies whether the text animation should be enabled or disabled.
	 * By the default, the animation is disabled.
	 *
	 * @param enable True to start animation when adding text, false to transition immediately
	 */
	fun setAnimationEnable(enable: Boolean) {
		isAnimationEnable = enable
	}

	/**
	 * Specifies whether the line (border) should be hidden or visible when text entered.
	 * By the default, this flag is false and the line is always drawn.
	 *
	 * @param hideLineWhenFilled true to hide line on a position where text entered,
	 * false to always show line
	 * @attr ref R.styleable#PinView_hideLineWhenFilled
	 */
	fun setHideLineWhenFilled(hideLineWhenFilled: Boolean) {
		mHideLineWhenFilled = hideLineWhenFilled
	}

	/** Xu ly nghiep vu cua ham setTextSize. */
	override fun setTextSize(size: Float) {
		super.setTextSize(size)
		updateCursorHeight()
	}

	/** Xu ly nghiep vu cua ham setTextSize. */
	override fun setTextSize(unit: Int, size: Float) {
		super.setTextSize(unit, size)
		updateCursorHeight()
	}
	//region ItemBackground
	/**
	 * Set the item background to a given resource. The resource should refer to
	 * a Drawable object or 0 to remove the item background.
	 *
	 * @param resId The identifier of the resource.
	 * @attr ref R.styleable#PinView_android_itemBackground
	 */
	fun setItemBackgroundResources(@DrawableRes resId: Int) {
		if (resId != 0 && mItemBackgroundResource != resId) {
			return
		}
		mItemBackground = ResourcesCompat.getDrawable(resources, resId, context.theme)
		setItemBackground(mItemBackground)
		mItemBackgroundResource = resId
	}

	/**
	 * Sets the item background color for this view.
	 *
	 * @param color the color of the item background
	 */
	fun setItemBackgroundColor(@ColorInt color: Int) {
		if (mItemBackground is ColorDrawable) {
			(mItemBackground?.mutate() as ColorDrawable).color = color
			mItemBackgroundResource = 0
		} else {
			setItemBackground(ColorDrawable(color))
		}
	}

	/**
	 * Set the item background to a given Drawable, or remove the background.
	 *
	 * @param background The Drawable to use as the item background, or null to remove the
	 * item background
	 */
	fun setItemBackground(background: Drawable?) {
		mItemBackgroundResource = 0
		mItemBackground = background
		invalidate()
	}
	//endregion
	//region Cursor
	/**
	 * @return Returns the width (in pixels) of cursor.
	 * @see .setCursorWidth
	 */
	/**
	 * Sets the width (in pixels) of cursor.
	 *
	 * @attr ref R.styleable#PinView_cursorWidth
	 * @see .getCursorWidth
	 */
	var cursorWidth: Int
		get() = mCursorWidth
		set(width) {
			mCursorWidth = width
			if (isCursorVisible()) {
				invalidateCursor(true)
			}
		}
	/**
	 * Gets the cursor color.
	 *
	 * @return Return current cursor color.
	 * @see .setCursorColor
	 */
	/**
	 * Sets the cursor color.
	 *
	 * @param color A color value in the form 0xAARRGGBB.
	 * Do not pass a resource ID. To get a color value from a resource ID, call
	 * [getColor][androidx.core.content.ContextCompat.getColor].
	 * @attr ref R.styleable#PinView_cursorColor
	 * @see .getCursorColor
	 */
	var cursorColor: Int
		get() = mCursorColor
		set(color) {
			mCursorColor = color
			if (isCursorVisible()) {
				invalidateCursor(true)
			}
		}

	/** Xu ly nghiep vu cua ham setCursorVisible. */
	override fun setCursorVisible(visible: Boolean) {
		if (isCursorVisible != visible) {
			isCursorVisible = visible
			invalidateCursor(isCursorVisible)
			makeBlink()
		}
	}

	/** Xu ly nghiep vu cua ham isCursorVisible. */
	override fun isCursorVisible(): Boolean {
		return isCursorVisible
	}

	/** Xu ly nghiep vu cua ham onScreenStateChanged. */
	override fun onScreenStateChanged(screenState: Int) {
		super.onScreenStateChanged(screenState)
		when (screenState) {
			SCREEN_STATE_ON -> resumeBlink()
			SCREEN_STATE_OFF -> suspendBlink()
		}
	}

	/** Xu ly nghiep vu cua ham onAttachedToWindow. */
	override fun onAttachedToWindow() {
		super.onAttachedToWindow()
		resumeBlink()
	}

	/** Xu ly nghiep vu cua ham onDetachedFromWindow. */
	override fun onDetachedFromWindow() {
		super.onDetachedFromWindow()
		suspendBlink()
	}

	/** Xu ly nghiep vu cua ham shouldBlink. */
	private fun shouldBlink(): Boolean {
		return isCursorVisible() && isFocused
	}

	/** Xu ly nghiep vu cua ham makeBlink. */
	private fun makeBlink() {
		if (shouldBlink()) {
			if (mBlink == null) {
				mBlink = Blink()
			}
			removeCallbacks(mBlink)
			drawCursor = false
			postDelayed(mBlink, BLINK.toLong())
		} else {
			if (mBlink != null) {
				removeCallbacks(mBlink)
			}
		}
	}

	/** Xu ly nghiep vu cua ham suspendBlink. */
	private fun suspendBlink() {
		if (mBlink != null) {
			mBlink!!.cancel()
			invalidateCursor(false)
		}
	}

	/** Xu ly nghiep vu cua ham resumeBlink. */
	private fun resumeBlink() {
		if (mBlink != null) {
			mBlink!!.uncancel()
			makeBlink()
		}
	}

	/** Xu ly nghiep vu cua ham invalidateCursor. */
	private fun invalidateCursor(showCursor: Boolean) {
		if (drawCursor != showCursor) {
			drawCursor = showCursor
			invalidate()
		}
	}

	/** Xu ly nghiep vu cua ham updateCursorHeight. */
	private fun updateCursorHeight() {
		val delta = 2 * dpToPx(2f)
		mCursorHeight = if (mPinItemHeight - textSize > delta) textSize + delta else textSize
	}

	private inner class Blink : Runnable {
		private var mCancelled = false
		/** Xu ly nghiep vu cua ham run. */
		override fun run() {
			if (mCancelled) {
				return
			}
			removeCallbacks(this)
			if (shouldBlink()) {
				invalidateCursor(!drawCursor)
				postDelayed(this, BLINK.toLong())
			}
		}

		/** Xu ly nghiep vu cua ham cancel. */
		fun cancel() {
			if (!mCancelled) {
				removeCallbacks(this)
				mCancelled = true
			}
		}

		/** Xu ly nghiep vu cua ham uncancel. */
		fun uncancel() {
			mCancelled = false
		}
	}

	//endregion
	//region Selection Menu
	/** Xu ly nghiep vu cua ham disableSelectionMenu. */
	private fun disableSelectionMenu() {
		customSelectionActionModeCallback = DefaultActionModeCallback()
		customInsertionActionModeCallback = object : DefaultActionModeCallback() {
			/** Xu ly nghiep vu cua ham onCreateActionMode. */
			override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
				menu.removeItem(android.R.id.autofill)
				return true
			}
		}
	}

	/** Xu ly nghiep vu cua ham isSuggestionsEnabled. */
	override fun isSuggestionsEnabled(): Boolean {
		return false
	}

	//endregion
	/** Xu ly nghiep vu cua ham dpToPx. */
	private fun dpToPx(dp: Float): Int {
		return (dp * resources.displayMetrics.density + 0.5f).toInt()
	}

	/** Mo ta vai tro cua DefaultActionModeCallback trong module hien tai. */
	private open class DefaultActionModeCallback : ActionMode.Callback {
		/** Xu ly nghiep vu cua ham onCreateActionMode. */
		override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
			return false
		}

		/** Xu ly nghiep vu cua ham onPrepareActionMode. */
		override fun onPrepareActionMode(mode: ActionMode, menu: Menu): Boolean {
			return false
		}

		/** Xu ly nghiep vu cua ham onActionItemClicked. */
		override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
			return false
		}

		/** Xu ly nghiep vu cua ham onDestroyActionMode. */
		override fun onDestroyActionMode(mode: ActionMode) {}
	}

	companion object {
		private const val TAG = "PinView"
		private const val DBG = false
		private const val BLINK = 500
		private const val DEFAULT_COUNT = 4
		private val NO_FILTERS = arrayOfNulls<InputFilter>(0)
		private val HIGHLIGHT_STATES = intArrayOf(
			android.R.attr.state_selected
		)
		private const val VIEW_TYPE_RECTANGLE = 0
		private const val VIEW_TYPE_LINE = 1
		private const val VIEW_TYPE_NONE = 2
	}
}
