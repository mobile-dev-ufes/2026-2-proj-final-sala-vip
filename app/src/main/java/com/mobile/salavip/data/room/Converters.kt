package com.mobile.salavip.data.room

import androidx.room.TypeConverter
import com.mobile.salavip.data.model.WatchStatus
import java.time.LocalDate

/**
 * Conversores que o Room usa para gravar no banco tipos diferentes.
 */
class Converters {

    /**
     * Converte o status para o texto gravado na coluna `status`.
     *
     * @param status status a gravar.
     * @return nome da constante, por exemplo `"WATCHED"`.
     */
    @TypeConverter
    fun watchStatusToString(status: WatchStatus): String{
        return status.name
    }

    /**
     * Converte o texto da coluna `status` de volta para [WatchStatus].
     *
     * @param status nome da constante gravado no banco.
     * @return o status correspondente.
     * @throws IllegalArgumentException se o texto não for o nome de nenhuma constante,
     * por exemplo depois de renomear uma constante do enum.
     */
    @TypeConverter
    fun stringToWatchStatus(status: String): WatchStatus{
        return WatchStatus.valueOf(status)
    }

    /**
     * Converte a data para o número gravado no banco.
     *
     * @param date data a gravar.
     * @return número de dias desde 1º de janeiro de 1970.
     */
    @TypeConverter
    fun localDateToLong(date: LocalDate): Long {
        return date.toEpochDay()
    }

    /**
     * Converte o número gravado no banco de volta para data.
     *
     * @param value número de dias desde 1º de janeiro de 1970.
     * @return a data correspondente.
     */
    @TypeConverter
    fun longToLocalDate(value: Long): LocalDate {
        return LocalDate.ofEpochDay(value)
    }

    /**
     * Converte a lista de números para texto, separando os itens por vírgula.
     * Usada nos ids de gênero dos filmes.
     *
     * @param list números a gravar.
     * @return texto como `"28,12,878"`; vazio se a lista for vazia.
     */
    @TypeConverter
    fun intListToString(list: List<Int>): String {
        return list.joinToString(",")
    }

    /**
     * Converte o texto separado por vírgulas de volta para lista de números.
     *
     * @param value texto gravado no banco, como `"28,12,878"`.
     * @return a lista de números; lista vazia se o texto estiver em branco.
     * @throws NumberFormatException se algum item não for um número inteiro.
     */
    @TypeConverter
    fun stringToIntList(value: String): List<Int> {
        return if (value.isBlank()) emptyList() else value.split(",").map { it.toInt() }
    }
}