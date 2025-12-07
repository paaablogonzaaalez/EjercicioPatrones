package test.modelo;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import modelo.escenario.Londres;
import modelo.personajes.Ratero;
import modelo.personajes.Rico;

public class PoblacionTest {

	@Test
	void test() {
		Londres londres = new Londres();
		List<Rico> historiaRicos = londres.getHistoriaRicos();
		int bienInicial = historiaRicos.get(0).getBien();
		londres.desarrollarLondres();
		int bienesTotales = historiaRicos.stream().mapToInt(Rico::getBien).sum();
		int totalRobado = bienInicial*historiaRicos.size() - bienesTotales;
		List<Ratero> historiaRateros = londres.getHistoriaRateros();
		int totalRateros = historiaRateros.stream().mapToInt(Ratero::getBotin).sum();
		long raterosEnCarcel = historiaRateros.stream().filter(Ratero::isEnCarcel).count();
		long totalCarcel = raterosEnCarcel*historiaRateros.get(0).getBotinSuficiente();
		assertTrue(totalRobado==totalRateros+totalCarcel);
	}

}
