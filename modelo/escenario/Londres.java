package modelo.escenario;

import java.util.ArrayList;
import java.util.List;

import modelo.OM.PoblacionOM;
import modelo.interfaces.Accionable;
import modelo.personajes.EstadoRatero;
import modelo.personajes.Policia;
import modelo.personajes.Ratero;
import modelo.personajes.Rico;

public class Londres implements Accionable {
	CuerpoPolicia cuerpoPolicia = new CuerpoPolicia();
	PoblacionOM poblacion = new PoblacionOM(cuerpoPolicia);
	List<Rico> ricos;
	List<Policia> policias;
	List<Ratero> rateros;
	List<Accionable> accionables;
	List<Rico> historiaRicos;
	List<Ratero> historiaRateros;

	public Londres() {
		super();
		policias = poblacion.getPolicias();
		ricos = poblacion.getRicos();
		rateros = poblacion.getRateros();
		accionables = new ArrayList<Accionable>();
		accionables.addAll(policias);
		accionables.addAll(ricos);
		accionables.addAll(rateros);
		historiaRicos = new ArrayList<Rico>();
		historiaRicos.addAll(ricos);
		historiaRateros = new ArrayList<Ratero>();
		historiaRateros.addAll(rateros);
	}

	@Override
	public void hacerUnMovimiento() {
		ricos.removeIf(r -> !r.isActivo());
		rateros.removeIf(r -> r.getEstado() == EstadoRatero.INACTIVO || ricos.size() == 0);
		if (ricos.size() == 0)
			policias.clear();
		accionables.clear();
		accionables.addAll(policias);
		accionables.addAll(ricos);
		accionables.addAll(rateros);
		if (!accionables.isEmpty()) {
			accionables.forEach(Accionable::hacerUnMovimiento);
			cuerpoPolicia.hacerUnMovimiento();
		}
	}

	public List<Rico> getHistoriaRicos() {
		return historiaRicos;
	}

	public List<Ratero> getHistoriaRateros() {
		return historiaRateros;
	}

	public void desarrollarLondres() {
		do {
			hacerUnMovimiento();
		} while (!accionables.isEmpty());
	}
}
