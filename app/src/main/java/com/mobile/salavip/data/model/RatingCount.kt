package com.mobile.salavip.data.model

/**
 * Quantidade de avaliações com uma mesma nota, usada no gráfico de notas.
 *
 * @property rating nota, de 0,5 a 5.
 * @property total quantas avaliações têm essa nota.
 */
data class RatingCount(val rating: Float, val total: Int)

