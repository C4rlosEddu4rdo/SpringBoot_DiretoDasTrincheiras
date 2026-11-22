package academy.devdojo.primeira_api.service;

import academy.devdojo.primeira_api.domain.Hero;


import academy.devdojo.primeira_api.repository.HeroRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.Collections.emptyList;


@ExtendWith(MockitoExtension.class)
class HeroServiceTest {
    @InjectMocks
    private HeroService heroService;
    @Mock
    private HeroRepository heroRepository;

    private final List<Hero> heroesList = new ArrayList<>();

    @BeforeEach
    void init(){
        var stu = new Hero(2L,"Stu","Avanço com rastro de fogo");
        var stu2 = new Hero(3L,"Stu","Hypercharge");
        var piper = new Hero(1L,"Piper","Deixar bombas ao pular de paraquedas");
        heroesList.addAll(List.of(piper,stu,stu2));
    }

    @Test
    void listAllOrFindByName_ReturnListAllOfHeroes_WhenParamNull(){
        BDDMockito.when(heroRepository.listAll()).thenReturn(heroesList);
        var listAll = heroService.listAllOrFindByName(null);
        Assertions.assertThat(listAll).isNotNull().hasSameElementsAs(heroesList);

    }
    @Test
    void listAllOrFindByName_ReturnEmptyListOfHeroes_WhenNotFoundHero(){
        String notFoundHero = "notFoundHero";
        BDDMockito.when(heroRepository.findByName(notFoundHero)).thenReturn(emptyList());
        var list = heroService.listAllOrFindByName(notFoundHero);
        Assertions.assertThat(list).isNotNull().isEmpty();
    }
    @Test
    void ListAllOrFindByName_ReturnListOnlyOneOrMoreHeroes_WhenHeroFound(){
        Hero firstHero = heroesList.getFirst();
        var expectedListHero = heroesList.stream()
                .filter(hero -> hero.getName().equals(firstHero.getName()))
                .toList();

        BDDMockito.when(heroRepository.findByName(firstHero.getName())).thenReturn(expectedListHero);
        //BDDMockito.when(heroRepository.findByName(first.getName())).thenReturn(List.of(first));

        List<Hero> byName = heroService.listAllOrFindByName(firstHero.getName());
        Assertions.assertThat(byName).isNotNull().hasSameElementsAs(expectedListHero);
    }
    @Test
    void findByIdOrElseThrow_ReturnHero_WhenHeroFound(){
        Hero first = heroesList.getFirst();
        BDDMockito.when(heroRepository.findById(first.getId())).thenReturn(Optional.of(first));
        Hero findById = heroService.findByIdOrElseThrow(first.getId());
        Assertions.assertThat(findById).isEqualTo(first);
    }
    @Test
    void findByIdOrElseThrow_ThrownResponseStatusException_WhenHeroIsNotFound(){
        Hero first = heroesList.getFirst();
        BDDMockito.when(heroRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.empty());
        Assertions.assertThatException().isThrownBy(() -> heroService.findByIdOrElseThrow(first.getId())).isInstanceOf(ResponseStatusException.class);
    }
    @Test
    void save_CreatedHero_WhenSuccessful() {
        Hero newHero = Hero.builder().id(99L).name("NewAnime").descriptionUltPower("NewDescription").build();
        BDDMockito.when(heroRepository.save(newHero)).thenReturn(newHero);
        var save = heroService.save(newHero);
        Assertions.assertThat(save).isEqualTo(newHero).hasNoNullFieldsOrProperties();
    }
    @Test
    void delete_RemoveHero_WhenSuccessful(){
        Hero first = heroesList.getFirst();
        BDDMockito.when(heroRepository.findById(first.getId())).thenReturn(Optional.of(first));
        Assertions.assertThatNoException().isThrownBy(() -> heroService.delete(first.getId()));
        BDDMockito.then(heroRepository).should().delete(first);
    }
    @Test
    void delete_ThrowResponseStatusException_WhenHeroIsNotFound(){
        Hero first = heroesList.getFirst();
        BDDMockito.when(heroRepository.findById(first.getId())).thenReturn(Optional.empty());
        Assertions.assertThatException().isThrownBy(() -> heroService.delete(first.getId())).isInstanceOf(ResponseStatusException.class);
    }
    @Test
    void update_UpdateHero_WhenSuccessful(){
        Hero updatedHero = heroesList.getFirst();
        updatedHero.setName("UpdatedHero");
        BDDMockito.when(heroRepository.findById(updatedHero.getId())).thenReturn(Optional.of(updatedHero));
        Assertions.assertThatNoException().isThrownBy(() -> heroService.update(updatedHero));
        BDDMockito.then(heroRepository).should().update(updatedHero);
    }
    @Test
    void update_ThrownResponseStatusException_WhenHeroIsNotFound() {
        Hero updatedHero = heroesList.getFirst();
        BDDMockito.when(heroRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.empty());
        Assertions.assertThatException().isThrownBy(() -> heroService.update(updatedHero)).isInstanceOf(ResponseStatusException.class);
    }
}