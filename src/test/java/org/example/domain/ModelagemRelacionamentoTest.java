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

class ModelagemRelacionamentoTest {

    private static EntityManagerFactory entityManagerFactory;

    @BeforeAll
    static void setUp() {
        entityManagerFactory = Persistence.createEntityManagerFactory("ExemploJPATest");
    }

    @AfterAll
    static void tearDown() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }

    @Test
    void devePersistirMarcaCarroEAcessorioComRelacionamentos() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();

        Marca marca = new Marca("Toyota");
        Carro carro = new Carro("Corolla", new BigDecimal("145000.00"));
        Acessorio multimidia = new Acessorio("Central multimidia");
        Acessorio cameraRe = new Acessorio("Camera de re");

        marca.adicionarCarro(carro);
        carro.adicionarAcessorio(multimidia);
        carro.adicionarAcessorio(cameraRe);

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
        assertEquals("Toyota", marcaSalva.getNome());
        assertEquals("Corolla", carroSalvo.getModelo());
        assertEquals(1, marcaSalva.getCarros().size());
        assertEquals(2, carroSalvo.getAcessorios().size());
        assertEquals(1, acessorioSalvo.getCarros().size());

        entityManager.close();
    }
}
