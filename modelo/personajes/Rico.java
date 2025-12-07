package modelo.personajes;

import static utiles.ShowMessages.showMessage;

import java.util.Optional;
import java.util.Random;

import modelo.escenario.Barrio;
import modelo.escenario.Posicion;
import modelo.interfaces.Accionable;
import modelo.interfaces.Deambulante;

public class Rico implements Deambulante, Accionable {
	private static int idActual = 1;
	private int id;
	private int bien = 100;
	private Posicion posicionActual;
	private int velocidad;
	private boolean activo = true;
	private int pasos = 0;
	private int pasosMaximos = 100;
	private Optional<Ratero> rateroAtracador = Optional.empty();

	public Rico() {
		super();
		id = idActual++;
		this.posicionActual = Barrio.Kensington.getPosicionAleatoriaEnBarrio();
	}

	@Override
	public void hacerUnMovimiento() {
		this.posicionActual = deambula(this.posicionActual, Barrio.Kensington);
		decideVolverACasa();

	}

	private void decideVolverACasa() {
		pasos++;
		if (pasos >= pasosMaximos) {
			activo = false;
			showMessage("Rico:decideVolverACasa sin ser atracado ", String.valueOf(id), false);
		}
	}

	/**
	 * Es el metodo al que llama el ratero para que atraque al rico
	 * 
	 * @param ratero
	 * @return true si ha avisado a la policia, false en caso contrario
	 */
	public boolean atracando(Ratero ratero) {
		bien = 0;
		boolean atracado = false;
		if (notaRobo()) {
			rateroAtracador = Optional.of(ratero);
			atracado = true;
		}
		showMessage("Rico:atracando ", String.valueOf(id), false);
		activo = false;
		return atracado;
	}

	public Optional<Ratero> getRateroAtracador() {
		return rateroAtracador;
	}

	private boolean notaRobo() {
		return new Random().nextBoolean();
	}

	public int getBien() {
		return bien;
	}

	public void setBien(int bien) {
		this.bien = bien;
	}

	public void setVelocidad(int velocidad) {
		this.velocidad = velocidad;
	}

	public int getId() {
		return id;
	}

	public boolean isActivo() {
		return activo;
	}

	@Override
	public int getVelocidad() {
		return velocidad;
	}

	@Override
	public Posicion getPosicion() {
		return posicionActual;
	}

	@Override
	public void setPosicion(Posicion posicion) {
		this.posicionActual = posicion;
	}

}
