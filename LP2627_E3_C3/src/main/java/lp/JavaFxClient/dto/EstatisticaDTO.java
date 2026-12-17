package lp.JavaFxClient.dto;

import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) que agrega os indicadores estatísticos do sistema
 * num determinado intervalo de datas para apresentação ao gestor no cliente JavaFX.
 *
 * @param dataInicio                 data de início do período analisado
 * @param dataFim                    data de fim do período analisado
 * @param objetosPerdidos            total de anúncios de objetos perdidos no período
 * @param objetosEncontrados         total de anúncios de objetos encontrados no período
 * @param objetosPerdidosResolvidos  total de anúncios de objetos perdidos marcados como resolvidos
 * @param categoriaMaisPerdida       designação da categoria com maior ocorrência em objetos perdidos
 * @param categoriaMaisEncontrada    designação da categoria com maior ocorrência em objetos encontrados
 * @param totalDenuncias             número total de denúncias registadas no período
 * @param denunciasAceites           número de denúncias aceites pelo gestor no período
 * @param utilizadoresBanidos        número de utilizadores que passaram a banidos no período
 */

public record EstatisticaDTO (
  LocalDate dataInicio, 
  LocalDate dataFim,
  int objetosPerdidos, 
  int objetosEncontrados, 
  int objetosPerdidosResolvidos,
  String categoriaMaisPerdida, 
  String categoriaMaisEncontrada,
  int totalDenuncias, 
  int denunciasAceites, 
  int utilizadoresBanidos
) {}

