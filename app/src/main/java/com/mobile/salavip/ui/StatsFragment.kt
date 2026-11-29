package com.mobile.salavip.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentStatsBinding
import com.mobile.salavip.viewModels.StatsVM
import java.util.Locale

/**
 * Tela Estatísticas: resume o diário do usuário com contadores e dois gráficos.
 *
 * Mostra quantos filmes o usuário viu, a média das notas, quantos filmes quer ver, a
 * distribuição das notas e os gêneros mais vistos. O gráfico de gêneros depende dos
 * filmes vistos e o de notas, das avaliações; sem nenhum filme visto, aparece uma
 * mensagem de tela vazia.
 */
class StatsFragment : Fragment() {

    private lateinit var binding: FragmentStatsBinding
    private lateinit var statsVM: StatsVM

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentStatsBinding.inflate(inflater, container, false)
        statsVM = ViewModelProvider(this).get(StatsVM::class.java)

        setObservers()
        setupRatingsChart()
        setupGenresChart()

        return binding.root
    }

    /**
     * Observa o [StatsVM] e atualiza os contadores e os gráficos sempre que os dados mudam.
     *
     * No gráfico de notas, só as notas inteiras ganham rótulo, para o eixo não ficar
     * poluído. No gráfico de gêneros, a ordem é invertida porque o gráfico horizontal
     * desenha o primeiro item embaixo; assim o gênero mais visto fica em cima.
     */
    private fun setObservers() {
        statsVM.watchedCount.observe(viewLifecycleOwner) { count ->
            binding.textStatsWatchedValue.text = count.toString()
            showGenres(count > 0)
        }

        statsVM.reviewCount.observe(viewLifecycleOwner) { count ->
            showRatings(count > 0)
        }

        statsVM.averageRating.observe(viewLifecycleOwner) { average ->
            if (average == null) {
                binding.textStatsAverageValue.text = getString(R.string.stats_value_empty)
            } else {
                binding.textStatsAverageValue.text = String.format(Locale.getDefault(), "%.1f", average)
            }
        }

        statsVM.wantToWatchCount.observe(viewLifecycleOwner) { count ->
            binding.textStatsHoursValue.text = count.toString()
        }

        statsVM.ratingDistribution.observe(viewLifecycleOwner) { ratings ->
            val entries = mutableListOf<BarEntry>()
            val labels = mutableListOf<String>()

            for (i in ratings.indices) {
                entries.add(BarEntry(i.toFloat(), ratings[i].total.toFloat()))
                val rating = ratings[i].rating
                if (rating % 1f == 0f) {
                    labels.add(rating.toInt().toString())
                } else {
                    labels.add("")
                }
            }

            val dataSet = BarDataSet(entries, "")
            dataSet.color = ContextCompat.getColor(requireContext(), R.color.accent)
            dataSet.setDrawValues(false)

            binding.chartRatings.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            binding.chartRatings.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            binding.chartRatings.xAxis.labelCount = labels.size
            binding.chartRatings.data = BarData(dataSet)
            binding.chartRatings.invalidate()
        }

        statsVM.topGenres.observe(viewLifecycleOwner) { genres ->
            val entries = mutableListOf<BarEntry>()
            val labels = mutableListOf<String>()

            for (i in genres.indices) {
                val position = genres.size - 1 - i
                entries.add(BarEntry(position.toFloat(), genres[i].second.toFloat()))
                labels.add(0, genres[i].first)
            }

            val dataSet = BarDataSet(entries, "")
            dataSet.color = ContextCompat.getColor(requireContext(), R.color.accent)
            dataSet.valueTextColor = ContextCompat.getColor(requireContext(), R.color.text_primary)
            dataSet.valueTextSize = 12f

            binding.chartGenres.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            binding.chartGenres.xAxis.labelCount = labels.size

            dataSet.setDrawValues(true)
            dataSet.valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return value.toInt().toString()
                }
            }

            var max = 0f
            for (entry in entries) {
                if (entry.y > max) max = entry.y
            }

            binding.chartGenres.axisLeft.axisMaximum = max * 1.2f
            binding.chartGenres.data = BarData(dataSet)
            binding.chartGenres.invalidate()
        }
    }

    /**
     * Mostra o gráfico de gêneros quando há filmes vistos, ou a mensagem de tela vazia
     * quando não há.
     *
     * @param hasWatched `true` se o usuário tiver pelo menos um filme na aba "Visto".
     */
    private fun showGenres(hasWatched: Boolean) {
        binding.viewCardGenres.isVisible = hasWatched
        binding.textStatsGenresTitle.isVisible = hasWatched
        binding.chartGenres.isVisible = hasWatched

        binding.textStatsEmpty.isVisible = !hasWatched
    }

    /**
     * Mostra o gráfico de notas quando há avaliações e o esconde quando não há.
     *
     * @param hasReviews `true` se o usuário tiver avaliado pelo menos um filme.
     */
    private fun showRatings(hasReviews: Boolean) {
        binding.viewCardRatings.isVisible = hasReviews
        binding.textStatsRatingsTitle.isVisible = hasReviews
        binding.textStatsRatingsSummary.isVisible = hasReviews
        binding.chartRatings.isVisible = hasReviews
    }

    /**
     * Configura a aparência do gráfico de notas: sem legenda, sem toque, eixo vertical
     * começando em zero e contando de 1 em 1.
     */
    private fun setupRatingsChart() {
        val chart = binding.chartRatings
        val textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)

        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.setTouchEnabled(false)
        chart.axisRight.isEnabled = false

        chart.axisLeft.axisMinimum = 0f
        chart.axisLeft.granularity = 1f
        chart.axisLeft.textColor = textColor
        chart.axisLeft.gridColor = ContextCompat.getColor(requireContext(), R.color.outline)

        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart.xAxis.setDrawGridLines(false)
        chart.xAxis.granularity = 1f
        chart.xAxis.textColor = textColor
    }

    /**
     * Configura a aparência do gráfico de gêneros: sem legenda, sem toque, sem eixo de
     * valores e com o total escrito ao lado de cada barra.
     */
    private fun setupGenresChart() {
        val chart = binding.chartGenres
        val textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)

        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.setTouchEnabled(false)
        chart.setNoDataText("")
        chart.axisLeft.isEnabled = false
        chart.axisRight.isEnabled = false
        chart.axisLeft.axisMinimum = 0f
        chart.setDrawValueAboveBar(true)

        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart.xAxis.setDrawGridLines(false)
        chart.xAxis.setDrawAxisLine(false)
        chart.xAxis.granularity = 1f
        chart.xAxis.textColor = textColor

    }
}