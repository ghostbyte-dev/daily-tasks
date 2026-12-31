package com.daniebeler.dailytasks.utils

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Duration

fun today(): LocalDate = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone())

fun tomorrow(): LocalDate = today().plus(1, DateTimeUnit.DAY)

fun timeUntilTomorrow(): Duration =
    tomorrow().atStartOfDayIn(TimeZoneContext.System.currentTimeZone()) - Clock.System.now()
