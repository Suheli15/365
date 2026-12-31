package com.example.data

import com.google.firebase.Timestamp

object SavingsCalculator {

    fun computeStats(entries: List<SavingsEntry>): DashboardStats {
        val currentDate = DhakaTime.currentDateKey()
        val currentMonth = DhakaTime.currentMonthKey()
        val validEntries = entries.filter { it.numberInt in 1..TOTAL_CHALLENGE_NUMBERS }
        val cutMap = validEntries.associateBy { it.numberInt }
        val totalSaved = validEntries.sumOf { it.amountInt }
        val cutCount = cutMap.size
        val remainingCount = (TOTAL_CHALLENGE_NUMBERS - cutCount).coerceAtLeast(0)
        val remainingAmount = (TOTAL_CHALLENGE_TARGET - totalSaved).coerceAtLeast(0)
        val progressPercent = (totalSaved.toFloat() / TOTAL_CHALLENGE_TARGET.toFloat()) * 100f
        val savedThisMonth = validEntries
            .filter { it.cutMonthDhaka == currentMonth }
            .sumOf { it.amountInt }
        val averageDeposit = if (cutCount > 0) totalSaved / cutCount else 0

        val sortedEntries = validEntries.sortedWith(
            compareByDescending<SavingsEntry> { it.createdAt ?: Timestamp(0, 0) }
                .thenByDescending { it.numberInt }
        )

        val cutDates = validEntries.mapNotNull { it.cutDateDhaka.takeIf { d -> d.length == 10 } }.toSet()
        val streakDays = computeStreakDays(cutDates, currentDate)
        val breakdownBars = computeBreakdownBars(validEntries, currentDate)
        val smartTip = buildSmartTip(cutMap.keys, remainingCount, remainingAmount)

        return DashboardStats(
            totalSaved = totalSaved,
            targetAmount = TOTAL_CHALLENGE_TARGET,
            remainingAmount = remainingAmount,
            progressPercent = progressPercent.coerceIn(0f, 100f),
            cutCount = cutCount,
            remainingCount = remainingCount,
            savedThisMonth = savedThisMonth,
            averageDeposit = averageDeposit,
            currentStreakDays = streakDays,
            breakdownBars = breakdownBars,
            smartTip = smartTip,
            cutMap = cutMap,
            sortedEntries = sortedEntries
        )
    }

    private fun computeStreakDays(cutDates: Set<String>, today: String): Int {
        if (cutDates.isEmpty()) return 0
        var anchor = today
        if (anchor !in cutDates) {
            val yesterday = DhakaTime.previousDateKey(today, 1)
            if (yesterday !in cutDates) return 0
            anchor = yesterday
        }
        var count = 0
        var cursor = anchor
        while (cursor in cutDates && count < 366) {
            count++
            cursor = DhakaTime.previousDateKey(cursor, 1)
        }
        return count
    }

    private fun computeBreakdownBars(entries: List<SavingsEntry>, today: String): List<DailyBarPoint> {
        val byDate = entries
            .filter { it.cutDateDhaka.length == 10 }
            .groupBy { it.cutDateDhaka }
            .mapValues { (_, list) -> list.sumOf { it.amountInt } }

        val days = (6 downTo 0).map { offset ->
            DhakaTime.previousDateKey(today, offset)
        }
        val maxVal = days.maxOfOrNull { byDate[it] ?: 0 } ?: 0
        return days.map { key ->
            val amt = byDate[key] ?: 0
            val dayLabel = key.takeLast(2).trimStart('0').ifEmpty { "0" }
            DailyBarPoint(
                label = dayLabel,
                amount = amt,
                isHighlighted = amt > 0 && (amt == maxVal || key == today)
            )
        }
    }

    private fun buildSmartTip(
        cutNumbers: Set<Int>,
        remainingCount: Int,
        remainingAmount: Int
    ): String {
        if (remainingCount == 0) {
            return "অভিনন্দন! আপনি 365টি নম্বরই কেটে 66,795 ৳ সঞ্চয় সম্পন্ন করেছেন।"
        }
        val remainingDesc = (TOTAL_CHALLENGE_NUMBERS downTo 1).filter { it !in cutNumbers }
        val largest = remainingDesc.firstOrNull() ?: return ""
        val smallest = remainingDesc.lastOrNull() ?: return ""
        return when {
            cutNumbers.isEmpty() ->
                "স্মার্ট পরামর্শ: বড় নম্বর আগে কাটলে শেষের চাপ কমবে (যেমন 365 বা 300)।"
            remainingCount <= 30 ->
                "আর মাত্র ${remainingCount}টি নম্বর (${DhakaTime.formatTaka(remainingAmount)}) বাকি! সবচেয়ে বড় বাকি নম্বর ${largest}।"
            largest >= 250 ->
                "স্মার্ট পরামর্শ: বড় নম্বর আগে কাটলে শেষের চাপ কমবে — পরের লক্ষ্য হতে পারে ${DhakaTime.formatTaka(largest)}।"
            else ->
                "ভালো গতি! সবচেয়ে বড় বাকি নম্বর ${largest}, সবচেয়ে ছোট ${smallest}।"
        }
    }

    fun groupByMonth(
        entries: List<SavingsEntry>,
        language: AppLanguage = AppLanguage.ENGLISH
    ): List<MonthGroup> {
        return entries
            .groupBy { it.cutMonthDhaka.ifBlank { DhakaTime.currentMonthKey() } }
            .entries
            .sortedByDescending { it.key }
            .map { (monthKey, items) ->
                val sorted = items.sortedWith(
                    compareByDescending<SavingsEntry> { it.createdAt ?: Timestamp(0, 0) }
                        .thenByDescending { it.numberInt }
                )
                MonthGroup(
                    monthKey = monthKey,
                    displayTitle = DhakaTime.formatMonthTitle(monthKey, language),
                    totalAmount = sorted.sumOf { it.amountInt },
                    entries = sorted
                )
            }
    }

    fun lookupAmount(rawAmount: Int, cutNumbers: Set<Int>): CutLookupResult {
        if (rawAmount <= 0) {
            return CutLookupResult.Invalid("Please enter an amount greater than 0.")
        }

        val remainingDesc = (TOTAL_CHALLENGE_NUMBERS downTo 1).filter { it !in cutNumbers }
        if (remainingDesc.isEmpty()) {
            return CutLookupResult.Impossible(
                requestedAmount = rawAmount,
                message = "All 365 numbers are already marked!"
            )
        }

        val remainingTotal = remainingDesc.sum()
        if (rawAmount > remainingTotal) {
            return CutLookupResult.Impossible(
                requestedAmount = rawAmount,
                message = "Total remaining numbers add up to ${DhakaTime.formatTaka(remainingTotal)}.",
                nearestLower = remainingTotal
            )
        }

        if (rawAmount in 1..TOTAL_CHALLENGE_NUMBERS && rawAmount !in cutNumbers) {
            return CutLookupResult.ExactMatch(rawAmount)
        }

        val reason = if (rawAmount > TOTAL_CHALLENGE_NUMBERS) {
            ComboReason.OVER_365
        } else {
            ComboReason.ALREADY_CUT
        }

        val combo = findFewestLargestCombo(rawAmount, remainingDesc)
        if (combo != null) {
            return CutLookupResult.SuggestedCombination(
                requestedAmount = rawAmount,
                numbers = combo,
                reason = reason
            )
        }

        val nearestLower = findNearestLower(rawAmount, remainingDesc)
        val nearestHigher = findNearestHigher(rawAmount, remainingDesc)
        return CutLookupResult.Impossible(
            requestedAmount = rawAmount,
            message = "Could not match ${DhakaTime.formatTaka(rawAmount)} exactly with remaining numbers.",
            nearestLower = nearestLower,
            nearestHigher = nearestHigher
        )
    }

    private fun findFewestLargestCombo(target: Int, remainingDesc: List<Int>): List<Int>? {
        val n = remainingDesc.size
        if (n == 0) return null

        val numSet = remainingDesc.toHashSet()
        for (a in remainingDesc) {
            if (a >= target) continue
            val b = target - a
            if (b < a && b in numSet) {
                return listOf(a, b)
            }
        }

        val prefixSum = IntArray(n + 1)
        for (i in 0 until n) {
            prefixSum[i + 1] = prefixSum[i] + remainingDesc[i]
        }

        var minK = 2
        while (minK <= n && prefixSum[minK] < target) {
            minK++
        }
        if (minK > n) return null

        val greedyCandidate = tryGreedyWithTailFix(target, remainingDesc)
        val maxSearchK = if (greedyCandidate != null) {
            minOf(greedyCandidate.size, minK + 2)
        } else {
            minOf(n, minK + 4)
        }

        var nodesVisited = 0
        val maxNodes = 80_000

        for (k in minK..maxSearchK) {
            if (greedyCandidate != null && k >= greedyCandidate.size) {
                return greedyCandidate
            }
            val path = IntArray(k)
            val found = dfsExactK(
                remaining = remainingDesc,
                prefixSum = prefixSum,
                startIndex = 0,
                depth = 0,
                k = k,
                needed = target,
                path = path,
                onVisit = {
                    nodesVisited++
                    nodesVisited <= maxNodes
                }
            )
            if (found) {
                return path.toList()
            }
            if (nodesVisited > maxNodes) {
                break
            }
        }

        return greedyCandidate ?: trySubsetSumFallback(target, remainingDesc)
    }

    private fun dfsExactK(
        remaining: List<Int>,
        prefixSum: IntArray,
        startIndex: Int,
        depth: Int,
        k: Int,
        needed: Int,
        path: IntArray,
        onVisit: () -> Boolean
    ): Boolean {
        val leftCount = k - depth
        val available = remaining.size - startIndex
        if (available < leftCount) return false

        val maxPossible = prefixSum[startIndex + leftCount] - prefixSum[startIndex]
        if (maxPossible < needed) return false

        val minPossible = prefixSum[remaining.size] - prefixSum[remaining.size - leftCount]
        if (minPossible > needed) return false

        if (leftCount == 1) {
            val idx = binarySearchDesc(remaining, startIndex, remaining.size - 1, needed)
            if (idx >= 0) {
                path[depth] = needed
                return true
            }
            return false
        }

        for (i in startIndex..(remaining.size - leftCount)) {
            if (!onVisit()) return false
            val v = remaining[i]
            if (v > needed) continue
            val maxFromI = prefixSum[i + leftCount] - prefixSum[i]
            if (maxFromI < needed) break

            path[depth] = v
            if (dfsExactK(remaining, prefixSum, i + 1, depth + 1, k, needed - v, path, onVisit)) {
                return true
            }
        }
        return false
    }

    private fun binarySearchDesc(list: List<Int>, lo: Int, hi: Int, target: Int): Int {
        var l = lo
        var r = hi
        while (l <= r) {
            val mid = (l + r) ushr 1
            val v = list[mid]
            when {
                v == target -> return mid
                v > target -> l = mid + 1
                else -> r = mid - 1
            }
        }
        return -1
    }

    private fun tryGreedyWithTailFix(target: Int, remainingDesc: List<Int>): List<Int>? {
        val chosen = ArrayList<Int>()
        var rem = target
        var idx = 0
        while (idx < remainingDesc.size && rem > 0) {
            val v = remainingDesc[idx]
            if (v <= rem) {
                chosen.add(v)
                rem -= v
            }
            idx++
        }
        if (rem == 0) return chosen

        if (chosen.isNotEmpty()) {
            val chosenSet = chosen.toHashSet()
            val last = chosen.removeAt(chosen.lastIndex)
            val needed = rem + last
            val unusedDesc = remainingDesc.filter { it !in chosenSet }
            val fixSet = unusedDesc.toHashSet()
            for (a in unusedDesc) {
                if (a == needed) {
                    chosen.add(a)
                    return chosen.sortedDescending()
                }
                val b = needed - a
                if (b < a && b in fixSet) {
                    chosen.add(a)
                    chosen.add(b)
                    return chosen.sortedDescending()
                }
            }
        }
        return null
    }

    private fun trySubsetSumFallback(target: Int, remainingDesc: List<Int>): List<Int>? {
        val dp = IntArray(target + 1) { -1 }
        dp[0] = 0
        val sortedAsc = remainingDesc.asReversed()
        for (num in sortedAsc) {
            if (num > target) break
            for (s in target downTo num) {
                if (dp[s] == -1 && dp[s - num] != -1) {
                    dp[s] = num
                }
            }
            if (dp[target] != -1) break
        }
        if (dp[target] == -1) return null
        val result = mutableListOf<Int>()
        var cur = target
        while (cur > 0) {
            val num = dp[cur]
            result.add(num)
            cur -= num
        }
        return result.sortedDescending()
    }

    private fun findNearestLower(target: Int, remainingDesc: List<Int>): Int? {
        var sum = 0
        for (v in remainingDesc) {
            if (sum + v <= target) sum += v
        }
        return if (sum > 0 && sum < target) sum else null
    }

    private fun findNearestHigher(target: Int, remainingDesc: List<Int>): Int? {
        var sum = 0
        for (v in remainingDesc) {
            sum += v
            if (sum > target) return sum
        }
        return null
    }

    fun buildCsvContent(entries: List<SavingsEntry>): String {
        val sb = StringBuilder()
        sb.appendLine("Number,Amount (BDT),Date (Asia/Dhaka),Month,Time Label,Batch ID")
        val ordered = entries.sortedWith(
            compareByDescending<SavingsEntry> { it.cutDateDhaka }
                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                .thenByDescending { it.numberInt }
        )
        for (entry in ordered) {
            val safeLabel = entry.cutTimeLabel.replace("\"", "\"\"")
            val safeBatch = (entry.batchId ?: "").replace("\"", "\"\"")
            sb.appendLine(
                "${entry.numberInt},${entry.amountInt},${entry.cutDateDhaka},${entry.cutMonthDhaka},\"$safeLabel\",\"$safeBatch\""
            )
        }
        return sb.toString()
    }
}
