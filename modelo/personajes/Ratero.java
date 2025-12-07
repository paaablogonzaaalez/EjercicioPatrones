package modelo.personajes;

import static utiles.ShowMessages.showMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import modelo.escenario.Barrio;
import modelo.escenario.Posicion;
import modelo.interfaces.Accionable;
import modelo.interfaces.Deambulante;
import static modelo.personajes.EstadoRatero.*;

public class Ratero implements Accionable, Deambulante {

	private static int idActual = 1;
	private int id;
	private Posicion posicionActual;
	private Posicion posicionRefugio;
	private int velocidad = 1;
	private int botin = 0;

	private int botinSuficiente = 100;
	private int radioBusqueda;
	private Optional<Rico> ricoObjetivoActual = Optional.empty();

	private List<Rico> ricos;
	private List<Policia> policias;
	private boolean enCarcel=false;

	
	private EstadoRatero estado;

	public Ratero(Posicion posicion, int radioBusqueda, int botinSuficiente, List<Rico> ricos, List<Policia> policias) {
		super();
		this.radioBusqueda = radioBusqueda;
		this.botinSuficiente = botinSuficiente;
		this.ricos = ricos;
		this.policias = policias;
		comenzarDia();
		id = idActual++;
	}

	
	@Override
	public void hacerUnMovimiento() {
		accion();
	}

	/**
	 * Esto es lo que realiza el ratero en un movimiento
	 * se puede encontrar en diferentes situaciones dependiendo
	 * de como le vaya el dia
	 */
	private void accion(){
				if (estado == null) {
			return;
		}

		switch (estado) {
			case BUSCANDO:
				// Lógica de Buscando
				seleccionarRicoObjetivoCercanoSinVigilancia(ricos, policias);
				if (ricoObjetivoActual.isPresent()) {
					incrementaVelocidad();
					estado = PERSIGUIENDO_OBJETIVO;
				} else {
					deambular();
				}
				break;

			case PERSIGUIENDO_OBJETIVO:
				// Lógica de PersiguiendoObjetivo
				if (ricoObjetivoActual.isEmpty()) {
					estado = BUSCANDO;
					return;
				}

				Rico rico = ricoObjetivoActual.get();
				Posicion destino = rico.getPosicion();

				if (posicionActual.isAlcanzado(destino)) {
					decrementaVelocidad();
					if (!controlarPolicia(policias)) {
						boolean perseguido = atracar();
						showMessage("Ratero:atracar", this.posicionActual.toString(), false);
						if (perseguido) {
							alarma();
							estado = HUYENDO;
						} else if (haTerminadoJornada()) {
							estado = HUYENDO;
						} else {
							// Robo exitoso sin alarma y aun quiere mas
							ricoObjetivoActual = Optional.empty();
							estado = BUSCANDO;
						}
					} else {
						// Policia cerca, abortar
						ricoObjetivoActual = Optional.empty();
						estado = BUSCANDO;
					}
				} else {
					moverA(destino);
				}
				break;

			case HUYENDO:
				// Lógica de Huyendo
				Posicion refugio = getPosicionRefugio();
				if (refugio.equals(posicionActual)) {
					decrementaVelocidad();
					estado = EstadoRatero.INACTIVO;
					mensajear();
				} else {
					moverA(refugio);
				}
				break;

			case INACTIVO:
				mensajear();
				break;
		}
	}

	

	public void comenzarDia() {
		seleccionarRefugio();
		posicionActual = new Posicion(posicionRefugio);
		// seleccionarDestino();
		this.estado = BUSCANDO;
		this.botin = 0;
	}

	private void seleccionarRefugio() {
		posicionRefugio = Barrio.whiteChapel.getPosicionCentral();
	}

	public List<Rico> establecerRicosActivosObjetivo(List<Rico> ricos) {
		// la lista de los ricos cercanos
		List<Rico> ricosActivos = new ArrayList<>();
		for (Rico rico : ricos) {
			if (rico.isActivo() && this.posicionActual.solapaMiArea(rico.getPosicion(), radioBusqueda)) {
				ricosActivos.add(rico);
			}
		}
		return ricosActivos;
	}

	/**
	 * selecciona el rico objetivo cercano, que depende del radio de accion del ratero, sin vigilancia
	 * que esta vigilado depende de la posicion y del radio de accion del policia.
	 * El resultado final es la seleccion del rico objetivo cercano sin vigilancia
	 * en la propiedad de la clase ricoObjetivoActual. Puede que no lo encuentre.
	 * 
	 * @param ricos ricos que quiero comprobar
	 * @param policias policias que quiero comprobar
	 */
	public void seleccionarRicoObjetivoCercanoSinVigilancia(List<Rico> ricos, List<Policia> policias) {
		List<Rico> ricosCercanos = establecerRicosActivosObjetivo(ricos);
		List<Rico> ricosCercanosSinVigilancia = isNotListProtegidoPorPolicia(ricosCercanos, policias);

		Rico ricoMasCercano = null;
		int distanciaMinima = Integer.MAX_VALUE;
		for (Rico rico : ricosCercanosSinVigilancia) {
			int distancia = posicionActual.getDistanciaCuadrado(rico.getPosicion());
			if (distancia < distanciaMinima) {
				distanciaMinima = distancia;
				ricoMasCercano = rico;
			}
		}
		ricoObjetivoActual = Optional.ofNullable(ricoMasCercano);
	}

	/**
	 * obtiene la lista de ricos que no estan protegidos por policias
	 * @param ricosCercanos
	 * @param policias
	 * @return
	 */
	private List<Rico> isNotListProtegidoPorPolicia(List<Rico> ricosCercanos, List<Policia> policias) {
		List<Rico> ricosSinProteccion = new ArrayList<>();
		for (Rico rico : ricosCercanos) {
			boolean protegido = false;
			for (Policia policia : policias) {
				if (rico.getPosicion().solapaMiArea(policia.getPosicion(), policia.getRadioAccion())) {
					protegido = true;
					break;
				}
			}
			if (!protegido) {
				ricosSinProteccion.add(rico);
			}
		}
		return ricosSinProteccion;
	}

	/**
	 * Nos dice si esta mi posicion dentro del radio de accion de policias
	 * 
	 * @param policias
	 * @return
	 */
	public boolean controlarPolicia(List<Policia> policias) {
		for (Policia policia : policias) {
			if (this.posicionActual.solapaMiArea(policia.getPosicion(), policia.getRadioAccion())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * atraca  al rico objetivo
	 * @return true si el rico avisa al cuerpo de policia
	 */
	public boolean atracar() {
		boolean alarmado = false;
		if (ricoObjetivoActual.isPresent()) {
			Rico rico = ricoObjetivoActual.get();
			if (rico.isActivo()) {
				showMessage("Ratero:atracar" + id, "con rico" + rico.getId(), false);
				this.botin += rico.getBien();
				alarmado = rico.atracando(this);
			}
		}
		return alarmado;
	}

	public void alarma() {
		incrementaVelocidad();
	}

	public void encarcelar() {
		botin = 0;
		enCarcel=true;
		estado = INACTIVO;
	}

	private void incrementaVelocidad() {
		velocidad *= 2;
	}

	private void decrementaVelocidad() {
		velocidad /= 2;
	}

	@Override
	public Posicion getPosicion() {
		return posicionActual;
	}

	@Override
	public int getVelocidad() {
		return velocidad;
	}

	public void setPosicion(Posicion posicionActual) {
		this.posicionActual = posicionActual;
	}

	public int getBotinSuficiente() {
		return botinSuficiente;
	}

	public void setBotinSuficiente(int botinSuficiente) {
		this.botinSuficiente = botinSuficiente;
	}

	public int getRadioAccion() {
		return radioBusqueda;
	}

	public void setRadioAccion(int radioAccion) {
		this.radioBusqueda = radioAccion;
	}

	public Optional<Rico> getRicoObjetivoActual() {
		return ricoObjetivoActual;
	}

	public void setRicoObjetivoActual(Rico rico) {
		if (rico == null) {
			this.ricoObjetivoActual = Optional.empty();
		} else {
			this.ricoObjetivoActual = Optional.of(rico);
		}
	}

	public int getRadioBusqueda() {
		return radioBusqueda;
	}

	public void setEstado(EstadoRatero estado) {
		this.estado = estado;
	}

	public int getBotin() {
		return botin;
	}

	public boolean isBotinSuficiente() {
		return this.botin >= this.botinSuficiente;
	}

	public boolean isEnCarcel() {
		return enCarcel;
	}
private void mensajear() {
		if (estado == INACTIVO) {
			if (this.botin >= this.botinSuficiente) {
				showMessage("Ratero:" + this.id, "Ha terminado su jornada",false);
			} else {
				showMessage("Ratero:" + this.id, "En la carcel",false);
			}
			showMessage("Ratero"+ this.id, "con " + this.botin + " de botin",false);
		}
	}

	public EstadoRatero getEstado() {
		return estado;
	}

	public void deambular() {
		this.posicionActual = deambula(this.posicionActual, Barrio.Kensington);
	}

	public void moverA(Posicion destino) {
		this.posicionActual.moveTo(destino, velocidad);
	}

	public boolean haTerminadoJornada() {
		return this.botin >= this.botinSuficiente;
	}

	public Posicion getPosicionRefugio() {
		return posicionRefugio;
	}
}
