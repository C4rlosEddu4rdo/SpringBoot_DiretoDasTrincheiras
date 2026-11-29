package academy.devdojo.primeira_api.controller;

import academy.devdojo.primeira_api.commons.FileUtils;
import academy.devdojo.primeira_api.commons.HeroUtils;
import academy.devdojo.primeira_api.config.ConnectionConfiguration;
import academy.devdojo.primeira_api.data.HeroData;
import academy.devdojo.primeira_api.domain.Hero;
import academy.devdojo.primeira_api.external.dependency.Connection;
import academy.devdojo.primeira_api.mapper.HeroMapperImpl;
import academy.devdojo.primeira_api.repository.HeroRepository;
import academy.devdojo.primeira_api.service.HeroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@WebMvcTest(HeroController.class)
//@ComponentScan(basePackages = "academy.devdojo")
@Import({HeroMapperImpl.class, HeroService.class, HeroData.class, HeroRepository.class,FileUtils.class,HeroUtils.class,ConnectionConfiguration.class})
//@ActiveProfiles("test")
class HeroControllerTest {
    private static final String URl = "/v1/hero";
    @Autowired
    private FileUtils fileUtils;
    @Autowired
    private HeroUtils heroUtils;
    @Autowired
    private MockMvc mockMvc;
    @MockitoSpyBean
    private HeroRepository heroRepository;
    @MockitoBean
    HeroData heroData;
    private List<Hero> heroes = new ArrayList<>();
    @BeforeEach
    void setUp() {
        heroes = heroUtils.newListOfHeroes();
    }

    @Test
    @DisplayName("GET/v1/hero Return List Of Heroes when argument is null ")
    void listAllOrFindByName_ReturnListAllOfHeroes_WhenArgumentIsNull() throws Exception {
        BDDMockito.when(heroData.getHeroes()).thenReturn(heroes);
        String formatter = fileUtils.readRosourceFile("hero/get-hero-null-name-200.json");

        mockMvc.perform(MockMvcRequestBuilders.get(URl))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(formatter));
    }

    @Test
    @DisplayName("GET/v1/hero?name=Piper Return List Only One Or More Hero when Hero is found")
    void listAllOrFindByName_ReturnListOnlyOneOrMoreOfHeroes_WhenHeroIsFound() throws Exception {
        var heroFirst = heroes.getFirst();
        var expectedList = heroes.stream().filter(hero -> hero.getName().equalsIgnoreCase(heroFirst.getName())).toList();
        BDDMockito.when(heroData.getHeroes()).thenReturn(expectedList);
        String formatter = fileUtils.readRosourceFile("hero/get-hero-piper-name-200.json");

        mockMvc.perform(MockMvcRequestBuilders.get(URl).param("name", heroFirst.getName()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(formatter));
    }

    @Test
    @DisplayName("GET/v1/hero?name=x Return Empty List when Hero is not found")
    void listAllOrFindByName_ReturnEmptyList_WhenHeroIsNotFound() throws Exception {
        String name = "x";
        BDDMockito.when(heroData.getHeroes()).thenReturn(Collections.emptyList());
        String readResourceFile = fileUtils.readRosourceFile("hero/get-hero-name-x-200.json");

        mockMvc.perform(MockMvcRequestBuilders.get(URl).param("name", name))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(readResourceFile));
    }

    @Test
    @DisplayName("GET/v1/hero/1 Return one Hero when is found")
    void findById_ReturnOneHero_WhenIsFound() throws Exception {
        var id = 1L;
        BDDMockito.when(heroData.getHeroes()).thenReturn(heroes);
        String readResourceFile = fileUtils.readRosourceFile("hero/get-hero-by-id-200.json");

        mockMvc.perform(MockMvcRequestBuilders.get(URl + "/{id}", id))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(readResourceFile));
    }

    @Test
    @DisplayName("GET/v1/hero/99 Throws ResponseStatusException 404 when hero is not found")
    void findById_ThrowsResponseStatusException_WhenIsNotFound() throws Exception {
        var id = 99L;
        BDDMockito.when(heroData.getHeroes()).thenReturn(heroes);

        mockMvc.perform(MockMvcRequestBuilders.get(URl + "/{id}", id))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    @DisplayName("POST v1/hero crate Hero")
    void save_CreatedHero_WhenSuccessful() throws Exception {
        var heroSave = heroUtils.newHeroToSave();
        var request = fileUtils.readRosourceFile("hero/post-request-hero-200.json");
        var response = fileUtils.readRosourceFile("hero/post-response-hero-201.json");
        BDDMockito.doReturn(heroSave).when(heroRepository).save(ArgumentMatchers.any());

        mockMvc.perform(MockMvcRequestBuilders.post(URl).content(request).contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.content().json(response));
    }

    @Test
    @DisplayName("PUT v1/hero update hero when successful")
    void update_UpdateHero_WhenSuccessful() throws Exception {
        BDDMockito.when(heroData.getHeroes()).thenReturn(heroes);
        var request = fileUtils.readRosourceFile("hero/put-request-hero-200.json");
        mockMvc.perform(MockMvcRequestBuilders.put(URl).content(request).contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @DisplayName("PUT v1/hero Thrown ResponseStatusException When Hero Is Not Found ")
    void update_ThrownResponseStatusException_WhenHeroIsNotFound() throws Exception {
        var request = fileUtils.readRosourceFile("hero/put-request-hero-404.json");
        mockMvc.perform(MockMvcRequestBuilders.put(URl).content(request).contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    @DisplayName("DELETE v1/hero/{id} Remove hero when hero is found")
    void delete_RemoveHero_WhenSuccessful() throws Exception {
        BDDMockito.when(heroData.getHeroes()).thenReturn(heroes);
        mockMvc.perform(MockMvcRequestBuilders.delete(URl+"/{id}", heroes.getFirst().getId()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    @DisplayName("DELETE v1/hero/99 thrown ResponseStatusException when hero is not found")
    void delete_ThrownResponseStatusException_WhenHeroIsNotFound() throws Exception {
        var idNotExist = 99L;
        BDDMockito.when(heroData.getHeroes()).thenReturn(heroes);
        mockMvc.perform(MockMvcRequestBuilders.delete(URl+"/{id}", idNotExist))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }


}