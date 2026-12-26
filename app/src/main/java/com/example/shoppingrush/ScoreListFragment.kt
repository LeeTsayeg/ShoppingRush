package com.example.shoppingrush

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.fragment.app.Fragment

class ScoreListFragment : Fragment(R.layout.fragment_score_list) {
    companion object {
        const val RESULT_KEY = "score_selected"
        const val KEY_INDEX = "score_index"
    }

    private var selectedIndex = -1
    private val scoreRows = mutableListOf<TableRow>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        selectedIndex = savedInstanceState?.getInt(KEY_INDEX, -1) ?: -1
        val table = view.findViewById<TableLayout>(R.id.score_table)
        val empty = view.findViewById<TextView>(R.id.scores_empty)
        val scores = ScoreStore(requireContext()).load()
        empty.visibility = if (scores.isEmpty()) View.VISIBLE else View.GONE
        scoreRows.clear()

        addRow(table, listOf("#", getString(R.string.points), getString(R.string.meters),
            getString(R.string.coins), getString(R.string.location)), true)

        scores.forEachIndexed { index, score ->
            val row = addRow(table, listOf(
                (index + 1).toString(),
                score.score.toString(),
                score.distance.toString(),
                score.coins.toString(),
                if (score.hasLocation) getString(R.string.location_yes) else "—"
            ), false)
            scoreRows.add(row)
            row.isFocusable = true
            row.contentDescription = getString(R.string.score_row_accessibility,
                index + 1, score.score, score.distance, score.coins)
            row.setOnClickListener {
                selectedIndex = index
                updateSelection()
                parentFragmentManager.setFragmentResult(RESULT_KEY, Bundle().apply { putInt(KEY_INDEX, index) })
            }
        }
        updateSelection()
    }

    private fun addRow(table: TableLayout, columns: List<String>, header: Boolean): TableRow {
        val padding = (8 * resources.displayMetrics.density).toInt()
        val row = TableRow(requireContext()).apply {
            gravity = android.view.Gravity.CENTER_VERTICAL
            minimumHeight = (44 * resources.displayMetrics.density).toInt()
            setBackgroundColor(Color.parseColor(if (header) "#211A20" else "#FFF0F4"))
        }
        columns.forEachIndexed { index, value ->
            val cell = TextView(requireContext()).apply {
                text = value
                setTextColor(Color.parseColor(if (header) "#FFFFFF" else "#211A20"))
                textSize = if (header) 12f else 14f
                if (header || index == 1) setTypeface(typeface, android.graphics.Typeface.BOLD)
                gravity = android.view.Gravity.CENTER
                setPadding(2, padding, 2, padding)
                layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT,
                    if (index == 0) 0.55f else if (index == 4) 1.15f else 1f)
            }
            row.addView(cell)
        }
        table.addView(row, TableLayout.LayoutParams(TableLayout.LayoutParams.MATCH_PARENT, TableLayout.LayoutParams.WRAP_CONTENT))
        return row
    }

    private fun updateSelection() {
        scoreRows.forEachIndexed { index, row ->
            row.setBackgroundColor(Color.parseColor(
                if (index == selectedIndex) "#ECAFC4" else if (index % 2 == 0) "#FFF0F4" else "#FAE7ED"
            ))
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_INDEX, selectedIndex)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        scoreRows.clear()
        super.onDestroyView()
    }
}
