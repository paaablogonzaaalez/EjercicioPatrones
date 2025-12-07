package modelo.OM;

import java.util.ArrayList;
import java.util.List;

import modelo.escenario.Barrio;
import modelo.escenario.CuerpoPolicia;
import modelo.personajes.Policia;
import modelo.personajes.Ratero;
import modelo.personajes.Rico;

public class PoblacionOM {
	private CuerpoPolicia cuerpoPolicia;
	private List<Rico> ricos;
	private List<Policia> policias;
	private List<Ratero> rateros;

	public PoblacionOM(CuerpoPolicia cuerpoPolicia) {
		super();
		this.cuerpoPolicia = cuerpoPolicia;
		ricos = createRicos(cuerpoPolicia);
		policias = createPolicias();
		this.cuerpoPolicia.setCuerpoPolicia(ricos, policias);
		rateros = createRateros();
	}

	public List<Policia> createPolicias() {
		ArrayList<Policia> policias = new ArrayList<>();

		Policia policia1 = new Policia();
		policia1.setPosicion(Barrio.Kensington.getPosicionAleatoriaEnBarrio());
		policia1.setRadioAccion(10);
		policias.add(policia1);

		Policia policia2 = new Policia();
		policia2.setPosicion(Barrio.Kensington.getPosicionAleatoriaEnBarrio());
		policia2.setRadioAccion(10);
		policias.add(policia2);

		return policias;
	}

	public List<Rico> createRicos(CuerpoPolicia cuerpoPolicia) {
		ArrayList<Rico> ricos = new ArrayList<>();

		Rico rico1 = new Rico();
		rico1.setPosicion(Barrio.Kensington.getPosicionAleatoriaEnBarrio());
		rico1.setBien(100);
		ricos.add(rico1);

		Rico rico2 = new Rico();
		rico2.setPosicion(Barrio.Kensington.getPosicionAleatoriaEnBarrio());
		rico2.setBien(100);
		ricos.add(rico2);

		Rico rico3 = new Rico();
		rico3.setPosicion(Barrio.Kensington.getPosicionAleatoriaEnBarrio());
		rico3.setBien(100);
		ricos.add(rico3);

		Rico rico4 = new Rico();
		rico4.setPosicion(Barrio.Kensington.getPosicionAleatoriaEnBarrio());
		rico4.setBien(100);
		ricos.add(rico4);

		return ricos;
	}

	public List<Ratero> createRateros() {
		ArrayList<Ratero> rateros = new ArrayList<>();

		rateros.add(new Ratero(Barrio.whiteChapel.getPosicionAleatoriaEnBarrio(), 50, 100, ricos, policias));
		rateros.add(new Ratero(Barrio.whiteChapel.getPosicionAleatoriaEnBarrio(), 50, 100, ricos, policias));
		rateros.add(new Ratero(Barrio.whiteChapel.getPosicionAleatoriaEnBarrio(), 50, 100, ricos, policias));
		rateros.add(new Ratero(Barrio.whiteChapel.getPosicionAleatoriaEnBarrio(), 50, 100, ricos, policias));

		return rateros;
	}

	public List<Rico> getRicos() {
		return ricos;
	}

	public List<Policia> getPolicias() {
		return policias;
	}

	public List<Ratero> getRateros() {
		return rateros;
	}

	public List<Rico> getRicos1() {
		ArrayList<Rico> ricos = new ArrayList<>();
		Rico rico1 = new Rico();
		rico1.setPosicion(Barrio.Kensington.getPosicionAleatoriaEnBarrio());
		rico1.setBien(100);
		ricos.add(rico1);
		return ricos;
	}

	public List<Policia> getPolicias1() {
		ArrayList<Policia> policias = new ArrayList<>();
		Policia policia1 = new Policia();
		policia1.setPosicion(Barrio.Kensington.getPosicionAleatoriaEnBarrio());
		policia1.setRadioAccion(10);
		policias.add(policia1);
		return policias;
	}

	public List<Ratero> getRateros1(List<Rico> ricos, List<Policia> policias) {
		ArrayList<Ratero> rateros = new ArrayList<>();
		rateros.add(new Ratero(Barrio.whiteChapel.getPosicionAleatoriaEnBarrio(), 50, 100, ricos, policias));
		return rateros;
	}
}
