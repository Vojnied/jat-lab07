package jez04.structure.test;

import cz.vsb.fei.kelvin.unittest.HasClassAnnotation;
import cz.vsb.fei.kelvin.unittest.HasPropertyWithAnnotation;
import cz.vsb.fei.kelvin.unittest.ProjectMatch;
import cz.vsb.fei.kelvin.unittest.StructureHelper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Named;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;

class ClassStructureTest {
    StructureHelper helper = StructureHelper.getInstance(ClassStructureTest.class);

    @Test
    void entityTest() {
        assertThat(helper, new ProjectMatch(3, new HasClassAnnotation(Entity.class)));
    }

    @Test
    void repositoryTest1() {
        assertThat(helper, new ProjectMatch(3, new HasClassAnnotation(ApplicationScoped.class)));
    }

    @Test
    void repositoryPersistenceContextTest() {
        assertThat(helper, new ProjectMatch(3, new HasPropertyWithAnnotation(PersistenceContext.class)));
    }

    @Test
    void controllerNamedTest() {
        assertThat(helper, new ProjectMatch(4, new HasClassAnnotation(Named.class)));
    }


    @Test
    void oneToManyTest() {
        assertThat(helper, new ProjectMatch(1, new HasPropertyWithAnnotation(OneToMany.class)));
    }

    @Test
    void manyToOneTest() {
        assertThat(helper, new ProjectMatch(1, new HasPropertyWithAnnotation(ManyToOne.class)));
    }

    @Test
    void converterTest() {
        assertThat(helper, new ProjectMatch(2, new HasClassAnnotation(FacesConverter.class)));
    }

}
