package org.example.domain;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ModelagemRelacionamentoPostgresTest {

    private static EntityManagerFactory entityManagerFactory;

    @BeforeAll
    static void setUp() {
        entityManagerFactory = Persistence.createEntityManagerFactory("ExemploJPA");
    }

    @AfterAll
    static void tearDown() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }

    @Test
    void devePersistirRelacionamentosNoPostgres() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        long sufixo = System.currentTimeMillis();

        Marca marca = new Marca("Toyota Postgres " + sufixo);
        Carro carro = new Carro("Corolla Postgres " + sufixo, new BigDecimal("149990.00"));
        Acessorio multimidia = new Acessorio("Multimidia Postgres " + sufixo);
        Acessorio sensor = new Acessorio("Sensor Postgres " + sufixo);

        marca.adicionarCarro(carro);
        carro.adicionarAcessorio(multimidia);
        carro.adicionarAcessorio(sensor);

        entityManager.getTransaction().begin();
        entityManager.persist(marca);
        entityManager.getTransaction().commit();
        entityManager.clear();

        Carro carroSalvo = entityManager.find(Carro.class, carro.getId());
        Marca marcaSalva = entityManager.find(Marca.class, marca.getId());
        Acessorio acessorioSalvo = entityManager.find(Acessorio.class, multimidia.getId());

        assertNotNull(carroSalvo);
        assertNotNull(marcaSalva);
        assertNotNull(acessorioSalvo);
        assertEquals(marca.getNome(), marcaSalva.getNome());
        assertEquals(carro.getModelo(), carroSalvo.getModelo());
        assertEquals(1, marcaSalva.getCarros().size());
        assertEquals(2, carroSalvo.getAcessorios().size());
        assertEquals(1, acessorioSalvo.getCarros().size());

        entityManager.getTransaction().begin();
        carroSalvo = entityManager.merge(carroSalvo);
        marcaSalva = entityManager.merge(marcaSalva);
        acessorioSalvo = entityManager.merge(acessorioSalvo);

        for (Acessorio acessorio : carroSalvo.getAcessorios().stream().toList()) {
            carroSalvo.removerAcessorio(acessorio);
        }

        entityManager.remove(carroSalvo);
        entityManager.remove(acessorioSalvo);
        Acessorio sensorSalvo = entityManager.find(Acessorio.class, sensor.getId());
        if (sensorSalvo != null) {
            entityManager.remove(sensorSalvo);
        }
        entityManager.remove(marcaSalva);
        entityManager.getTransaction().commit();

        entityManager.close();
    }
}
