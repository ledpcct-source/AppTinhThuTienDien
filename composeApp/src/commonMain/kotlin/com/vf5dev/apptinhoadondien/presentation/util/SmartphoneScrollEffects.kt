package com.vf5dev.apptinhoadondien.presentation.util

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Tạo hiệu ứng cuộn kiểu vuốt trên smartphone (kéo thả trực tiếp bằng chuột hoặc ngón tay,
 * trượt quán tính mượt mà khi thả tay và đàn hồi nhẹ khi chạm mép đầu/cuối).
 *
 * Trên màn hình cảm ứng (PointerType.Touch), Compose đã xử lý vuốt gốc nên bộ lọc này
 * chỉ kích hoạt cho thao tác kéo chuột/trackpad trên Desktop để tránh xung đột.
 */
fun Modifier.smartphoneSwipeScroll(
    state: ScrollableState,
    orientation: Orientation = Orientation.Vertical,
    enableBounce: Boolean = true
): Modifier = composed {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxBouncePx = with(density) { 64.dp.toPx() }
    val overscrollOffset = remember { Animatable(0f) }
    var activeFlingJob by remember { mutableStateOf<Job?>(null) }

    this
        .clipToBounds()
        .graphicsLayer {
            val offset = overscrollOffset.value
            if (orientation == Orientation.Vertical) {
                translationY = offset
            } else {
                translationX = offset
            }
        }
        .pointerInput(state, orientation, enableBounce) {
            val touchSlop = viewConfiguration.touchSlop
            val velocityTracker = VelocityTracker()

            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                // Trên thiết bị cảm ứng Android/iOS, giữ nguyên vuốt quán tính gốc của hệ thống
                if (down.type == PointerType.Touch) return@awaitEachGesture

                activeFlingJob?.cancel()
                if (abs(overscrollOffset.value) > 0.5f) {
                    scope.launch { overscrollOffset.snapTo(0f) }
                }

                velocityTracker.resetTracking()
                velocityTracker.addPosition(down.uptimeMillis, down.position)

                val startPos = down.position
                var lastPos = down.position
                var isDragging = false

                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                    if (change == null || !change.pressed) {
                        break
                    }

                    val totalDx = change.position.x - startPos.x
                    val totalDy = change.position.y - startPos.y

                    if (!isDragging) {
                        val primaryTotal = if (orientation == Orientation.Vertical) abs(totalDy) else abs(totalDx)
                        val crossTotal = if (orientation == Orientation.Vertical) abs(totalDx) else abs(totalDy)

                        // Nếu người dùng đang vuốt theo trục vuông góc (VD: vuốt ngang trên thanh chip bên trong danh sách dọc)
                        if (crossTotal > touchSlop && crossTotal > primaryTotal * 1.15f) {
                            return@awaitEachGesture
                        }

                        if (primaryTotal > touchSlop) {
                            isDragging = true
                            lastPos = change.position
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            change.consume()
                        }
                    } else {
                        change.consume()
                        velocityTracker.addPosition(change.uptimeMillis, change.position)

                        val delta = if (orientation == Orientation.Vertical) {
                            change.position.y - lastPos.y
                        } else {
                            change.position.x - lastPos.x
                        }
                        lastPos = change.position

                        if (delta != 0f) {
                            val currentBounce = overscrollOffset.value
                            if (enableBounce && ((currentBounce > 0f && delta < 0f) || (currentBounce < 0f && delta > 0f))) {
                                // Kéo ngược lại từ trạng thái đang nảy ở mép
                                val nextBounce = if (currentBounce > 0f) {
                                    (currentBounce + delta).coerceAtLeast(0f)
                                } else {
                                    (currentBounce + delta).coerceAtMost(0f)
                                }
                                val leftoverDelta = (currentBounce + delta) - nextBounce
                                scope.launch { overscrollOffset.snapTo(nextBounce) }
                                if (leftoverDelta != 0f) {
                                    state.dispatchRawDelta(-leftoverDelta)
                                }
                            } else {
                                val consumed = state.dispatchRawDelta(-delta)
                                val unconsumed = (-delta) - consumed
                                if (enableBounce && abs(unconsumed) > 0.25f) {
                                    val nextBounce = (overscrollOffset.value - unconsumed * 0.35f)
                                        .coerceIn(-maxBouncePx, maxBouncePx)
                                    scope.launch { overscrollOffset.snapTo(nextBounce) }
                                }
                            }
                        }
                    }
                }

                if (isDragging) {
                    val trackerVelocity = velocityTracker.calculateVelocity()
                    val primaryVelocity = if (orientation == Orientation.Vertical) trackerVelocity.y else trackerVelocity.x

                    if (abs(overscrollOffset.value) > 0.5f) {
                        activeFlingJob = scope.launch {
                            overscrollOffset.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.68f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                    } else if (abs(primaryVelocity) > 120f) {
                        activeFlingJob = scope.launch {
                            var previousValue = 0f
                            val decay = exponentialDecay<Float>(frictionMultiplier = 1.05f)
                            var hitBoundaryVelocity = 0f

                            state.scroll(MutatePriority.UserInput) {
                                AnimationState(
                                    initialValue = 0f,
                                    initialVelocity = -primaryVelocity
                                ).animateDecay(decay) {
                                    val stepDelta = value - previousValue
                                    previousValue = value
                                    if (abs(stepDelta) > 0.01f) {
                                        val consumed = scrollBy(stepDelta)
                                        if (abs(stepDelta - consumed) > 1.5f) {
                                            hitBoundaryVelocity = -velocity
                                            cancelAnimation()
                                        }
                                    }
                                }
                            }

                            if (enableBounce && abs(hitBoundaryVelocity) > 250f) {
                                val bumpTarget = (hitBoundaryVelocity * 0.018f).coerceIn(-maxBouncePx * 0.6f, maxBouncePx * 0.6f)
                                overscrollOffset.animateTo(
                                    targetValue = bumpTarget,
                                    animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessHigh)
                                )
                                overscrollOffset.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow)
                                )
                            }
                        }
                    }
                }
            }
        }
}

/**
 * Hỗ trợ vuốt trái/phải mượt mà để chuyển trang (HorizontalPager) bằng chuột trên Desktop
 * tương tự thao tác vuốt chuyển tab trên điện thoại thông minh.
 */
fun Modifier.smartphonePagerSwipe(
    pagerState: PagerState
): Modifier = composed {
    val scope = rememberCoroutineScope()
    var activeSnapJob by remember { mutableStateOf<Job?>(null) }

    this.pointerInput(pagerState) {
        val touchSlop = viewConfiguration.touchSlop
        val velocityTracker = VelocityTracker()

        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (down.type == PointerType.Touch) return@awaitEachGesture

            activeSnapJob?.cancel()
            velocityTracker.resetTracking()
            velocityTracker.addPosition(down.uptimeMillis, down.position)

            val startPos = down.position
            var lastPos = down.position
            var isDragging = false

            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                if (change == null || !change.pressed) {
                    break
                }

                val totalDx = change.position.x - startPos.x
                val totalDy = change.position.y - startPos.y

                if (!isDragging) {
                    if (abs(totalDy) > touchSlop && abs(totalDy) > abs(totalDx) * 1.15f) {
                        return@awaitEachGesture
                    }
                    if (abs(totalDx) > touchSlop) {
                        isDragging = true
                        lastPos = change.position
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        change.consume()
                    }
                } else {
                    change.consume()
                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                    val dx = change.position.x - lastPos.x
                    lastPos = change.position
                    if (dx != 0f) {
                        pagerState.dispatchRawDelta(-dx)
                    }
                }
            }

            if (isDragging) {
                val vx = velocityTracker.calculateVelocity().x
                val curPage = pagerState.currentPage
                val offsetFraction = pagerState.currentPageOffsetFraction

                val targetPage = when {
                    vx < -380f -> (curPage + 1).coerceAtMost(pagerState.pageCount - 1)
                    vx > 380f -> (curPage - 1).coerceAtLeast(0)
                    offsetFraction > 0.25f -> (curPage + 1).coerceAtMost(pagerState.pageCount - 1)
                    offsetFraction < -0.25f -> (curPage - 1).coerceAtLeast(0)
                    else -> curPage
                }

                activeSnapJob = scope.launch {
                    pagerState.animateScrollToPage(targetPage)
                }
            }
        }
    }
}
