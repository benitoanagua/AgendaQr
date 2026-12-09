package com.agendaqr.core.ui.spec

import androidx.compose.ui.unit.Dp
import com.agendaqr.core.ui.theme.AqCorner
import com.agendaqr.core.ui.theme.AqLayout
import com.agendaqr.core.ui.theme.AqSize

/**
 * Lado `Aq*` de la prueba de conformidad contra la spec (ADR-0063): las métricas que
 * el componente produce, expresadas con los mismos tokens que consume. La
 * prueba compara cada fila de [SpecFixtures] (JSON de la spec) contra
 * estos valores con tolerancia 0 dp; un `null` indica que la métrica no es
 * un invariante del componente (p. ej. alto de un frame o padding derivado
 * del centrado) y no se compara.
 *
 * Cuando la spec no especifica una métrica la fila llega con -1 y la prueba
 * la omite; las excepciones de cobertura (componentes sin familia en la
 * spec) están en `spec/excepciones.json`.
 */
object SpecActuals {

    /** Métricas en dp; `null` = no verificable para ese componente. */
    data class Actual(
        val width: Int? = null,
        val height: Int? = null,
        val radius: Int? = null,
        val padTop: Int? = null,
        val padRight: Int? = null,
        val padBottom: Int? = null,
        val padLeft: Int? = null,
        val gap: Int? = null,
        val border: Int? = null,
    )

    private fun i(dp: Dp): Int = dp.value.toInt()

    /** Token de tamaño por etiqueta del fixture. */
    private fun sizeOf(label: String): Dp = when (label) {
        "x6s" -> AqSize.X6s
        "x5s" -> AqSize.X5s
        "x4s" -> AqSize.X4s
        "x3s" -> AqSize.X3s
        "x2s" -> AqSize.X2s
        "xs" -> AqSize.Xs
        "sm" -> AqSize.Sm
        "md" -> AqSize.Md
        "lg" -> AqSize.Lg
        "xl" -> AqSize.Xl
        "x2l" -> AqSize.X2l
        else -> throw IllegalArgumentException("tamaño desconocido: '$label'")
    }

    /** Resuelve las métricas reales del componente para (component, tamaño). */
    fun probe(component: String, size: String): Actual? = when (component) {
        "AqAccordion" -> {
            val (height, padH) = when (size) {
                "sm" -> AqSize.Sm to AqSize.X4s
                "md" -> AqSize.Md to AqSize.X3s
                "lg" -> AqSize.Lg to AqSize.X3s
                else -> AqSize.Xl to AqSize.X2s
            }
            Actual(
                height = i(height),
                radius = i(AqCorner.InteractiveSm),
                padRight = i(padH),
                padLeft = i(padH),
            )
        }

        "AqAlert" -> Actual(
            height = i(AqSize.Xl),
            radius = i(AqCorner.InteractiveSm),
            padTop = i(AqSize.X2s),
            padRight = i(AqSize.X2s),
            padBottom = i(AqSize.X2s),
            padLeft = i(AqSize.X2s),
            gap = i(AqSize.X4s),
        )

        "AqAuthCode" -> Actual(
            height = i(AqSize.Xl),
            radius = i(AqCorner.InteractiveSm),
            gap = i(AqSize.X4s),
        )

        "AqAvatar" -> Actual(
            width = i(sizeOf(size)),
            height = i(sizeOf(size)),
        )

        "AqBottomSheet" -> Actual(
            radius = i(AqCorner.SurfaceMd),
        )

        "AqBreadcrumb" -> Actual(gap = i(AqLayout.BreadcrumbGap))

        "AqButton" -> {
            val height = when (size) {
                "xs" -> AqLayout.ButtonHeightXs
                "sm" -> AqLayout.ButtonHeightSm
                "md" -> AqLayout.ButtonHeightMd
                "lg" -> AqLayout.ButtonHeightLg
                else -> AqLayout.ButtonHeightXl
            }
            val padH = when (size) {
                "xs" -> AqLayout.ButtonPaddingHorizontalXs
                "sm" -> AqLayout.ButtonPaddingHorizontalSm
                "md" -> AqLayout.ButtonPaddingHorizontalMd
                "lg" -> AqLayout.ButtonPaddingHorizontalLg
                else -> AqLayout.ButtonPaddingHorizontalXl
            }
            val radius = when (size) {
                "xs" -> AqCorner.InteractiveXs
                "xl" -> AqCorner.InteractiveMd
                else -> AqCorner.InteractiveSm
            }
            Actual(
                height = i(height),
                radius = i(radius),
                padRight = i(padH),
                padLeft = i(padH),
            )
        }

        "AqCheckbox" -> Actual(width = i(AqSize.Xs), height = i(AqSize.Xs))

        "AqChip" -> {
            val (height, padH, radius) = when (size) {
                "sm" -> Triple(AqSize.Sm, AqSize.X3s, AqCorner.InteractiveXs)
                else -> Triple(AqSize.Md, AqSize.X2s, AqCorner.InteractiveSm)
            }
            Actual(
                height = i(height),
                radius = i(radius),
                padRight = i(padH),
                padLeft = i(padH),
            )
        }

        "AqCircularLoader" -> Actual(
            width = i(sizeOf(size)),
            height = i(sizeOf(size)),
        )

        "AqCircularProgress" -> Actual(
            width = i(sizeOf(size)),
            height = i(sizeOf(size)),
        )

        "AqCombobox", "AqSelect", "AqSearchInput", "AqTextInput" -> {
            val height = sizeOf(size)
            val radius = if (size == "sm") AqCorner.InteractiveXs else AqCorner.InteractiveSm
            Actual(
                height = i(height),
                radius = i(radius),
                border = if (component == "AqCombobox") {
                    i(com.agendaqr.core.ui.theme.AqMetrics.Border)
                } else {
                    null
                },
            )
        }

        "AqDrawer" -> Actual(
            width = i(AqLayout.DrawerWidth),
            radius = i(AqCorner.SurfaceMd),
        )

        "AqDropdown" -> Actual(
            radius = i(AqCorner.InteractiveMd),
            padTop = i(AqLayout.DropdownContentPadding),
            padRight = i(AqLayout.DropdownContentPadding),
            padBottom = i(AqLayout.DropdownContentPadding),
            padLeft = i(AqLayout.DropdownContentPadding),
        )

        "AqEmptyPlaceholder" -> Actual(gap = i(AqSize.X4s))

        "AqLeaderboard" -> Actual(gap = i(AqSize.X3s))

        "AqLinearLoader" -> Actual(height = i(sizeOf(size)))

        "AqLinearProgress" -> Actual(height = i(AqSize.X4s)) // barra fija 8 dp

        "AqMenuItem" -> Actual(
            height = i(AqSize.Md),
            radius = i(AqCorner.InteractiveSm),
        )

        "AqModal" -> Actual(
            radius = i(AqCorner.InteractiveMd),
            padTop = i(AqSize.X4s),
            padRight = i(AqSize.X4s),
            padBottom = i(AqSize.X4s),
            padLeft = i(AqSize.X4s),
        )

        "AqPagination" -> Actual(
            height = i(AqSize.Sm),
            gap = i(AqSize.X5s),
        )

        "AqPillTab", "AqTabBar" -> {
            val height = if (size == "sm") AqSize.Sm else AqSize.Md
            val padH = when {
                component == "AqPillTab" && size == "sm" -> AqSize.X3s
                component == "AqPillTab" -> AqSize.X2s
                size == "sm" -> AqSize.X4s
                else -> AqSize.X2s
            }
            val radiusDp = if (component == "AqPillTab") {
                if (size == "sm") AqCorner.InteractiveXs else AqCorner.InteractiveSm
            } else {
                null
            }
            Actual(
                height = i(height),
                radius = radiusDp?.let { i(it) },
                padRight = i(padH),
                padLeft = i(padH),
            )
        }

        "AqPopover" -> Actual(
            radius = i(AqCorner.InteractiveMd),
            padTop = i(AqLayout.PopoverContentPadding),
            padRight = i(AqLayout.PopoverContentPadding),
            padBottom = i(AqLayout.PopoverContentPadding),
            padLeft = i(AqLayout.PopoverContentPadding),
        )

        "AqProgressPin" -> Actual(
            width = i(AqLayout.ProgressPinWidth),
            radius = i(AqCorner.InteractiveSm),
        )

        "AqProgressBar" -> Actual(height = i(AqSize.X4s))

        "AqRadio" -> Actual(width = i(AqSize.Xs), height = i(AqSize.Xs))

        "AqSegmentedControl" -> {
            val height = if (size == "sm") AqSize.Md else AqSize.Lg
            val padH = if (size == "sm") AqSize.X3s else AqSize.X2s
            val gap = if (size == "sm") AqSize.X5s else AqSize.X4s
            Actual(
                height = i(height),
                radius = i(AqCorner.InteractiveSm),
                padTop = 0,
                padRight = i(padH),
                padBottom = 0,
                padLeft = i(padH),
                gap = i(gap),
            )
        }

        "AqSidebar" -> Actual(
            width = i(AqLayout.SidebarWidthExpanded),
            radius = i(AqCorner.SurfaceMd),
            padTop = i(AqSize.X4s),
            padRight = i(AqSize.X4s),
            padBottom = i(AqSize.X4s),
            padLeft = i(AqSize.X4s),
            gap = i(AqSize.X2s),
        )

        "AqSwitch" -> {
            val (w, h, r) = when (size) {
                "x2s" -> Triple(32, 16, AqLayout.SwitchCornerRadiusX2s)
                "xs" -> Triple(44, 24, AqLayout.SwitchCornerRadiusXs)
                else -> Triple(60, 32, AqLayout.SwitchCornerRadiusSm)
            }
            Actual(width = w, height = h, radius = i(r))
        }

        "AqTable" -> Actual()

        "AqTag" -> {
            val height = if (size == "x2s") AqSize.X2s else AqSize.Xs
            Actual(
                height = i(height),
                radius = i(AqCorner.InteractiveXs),
                padRight = i(AqSize.X4s),
                padLeft = i(AqSize.X4s),
            )
        }

        "AqTextArea" -> Actual(
            height = i(AqLayout.TextAreaHeight),
            radius = i(AqCorner.InteractiveSm),
            border = i(com.agendaqr.core.ui.theme.AqMetrics.Border),
        )

        "AqTextInputGroup" -> Actual(
            radius = i(AqCorner.InteractiveSm),
        )

        "AqToast" -> Actual(
            radius = i(AqCorner.SurfaceSm),
            padTop = i(AqSize.X2s),
            padRight = i(AqSize.X2s),
            padBottom = i(AqSize.X2s),
            padLeft = i(AqSize.X2s),
            gap = i(AqSize.X2s),
        )

        "AqTooltip" -> Actual(
            radius = i(AqCorner.InteractiveXs),
            padTop = i(AqSize.X3s),
            padRight = i(AqSize.X3s),
            padBottom = i(AqSize.X3s),
            padLeft = i(AqSize.X3s),
            border = i(com.agendaqr.core.ui.theme.AqMetrics.Border),
        )

        else -> null
    }
}
