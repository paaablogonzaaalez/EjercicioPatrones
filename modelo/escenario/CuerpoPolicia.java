package modelo.escenario;

import java.util.List;

import modelo.interfaces.Accionable;
import modelo.personajes.Policia;
import modelo.personajes.Ratero;
import modelo.personajes.Rico;

public class CuerpoPolicia implements Accionable {
	private List<Policia> policias;
	private List<Rico> ricos;

	@Override
	public void hacerUnMovimiento() {
		ricos.forEach(rico -> {
			rico.getRateroAtracador().ifPresent(this::avisar);
		});
	}

	/**
	 * Avisa a un policia para que inicie la persecucion al ratero
	 * 
	 * @param ratero
	 */
	public void avisar(Ratero ratero) {
		Policia policia = buscarPoliciaMasCercano(ratero);
		if (policia != null) {
			policia.iniciarPersecucion(ratero);
		}
	}

	/**
	 * Busca el policia mas cercano al ratero
	 * 
	 * @param ratero
	 * @return el policia mas cercano al ratero
	 */
	private Policia buscarPoliciaMasCercano(Ratero ratero) {
		Policia policiaMasCercano = null;
		int distanciaMinima = Integer.MAX_VALUE;
		for (Policia policia : policias) {
			int distancia = policia.getPosicion().getDistanciaCuadrado(ratero.getPosicion());
			if (distancia < distanciaMinima) {
				distanciaMinima = distancia;
				policiaMasCercano = policia;
			}
		}
		return policiaMasCercano;
	}

	public List<Policia> getPolicias() {
		return policias;
	}

	public void setCuerpoPolicia(List<Rico> ricos, List<Policia> policias) {
		this.ricos = ricos;
		this.policias = policias;
	}

}
