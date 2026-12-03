package academy.devdojo.primeira_api.controller;

import academy.devdojo.primeira_api.commons.AnimeUtils;
import academy.devdojo.primeira_api.commons.FileUtils;
import academy.devdojo.primeira_api.config.ConnectionConfiguration;
import academy.devdojo.primeira_api.data.AnimeData;
import academy.devdojo.primeira_api.domain.Anime;
import academy.devdojo.primeira_api.mapper.AnimeMapperImpl;
import academy.devdojo.primeira_api.repository.AnimeRepository;
import academy.devdojo.primeira_api.service.AnimeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.ArrayList;
import java.util.List;

@WebMvcTest(AnimeController.class)
@Import({AnimeService.class, AnimeUtils.class, AnimeRepository.class, FileUtils.class, AnimeMapperImpl.class, ConnectionConfiguration.class})
public class AnimeControllerTest {
    private static final String URL = "/v1/anime";
    private List<Anime> animesList = new ArrayList<>();
    @Autowired
    private AnimeUtils animeUtils;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private FileUtils fileUtils;
    @MockitoBean
    private AnimeData animeData;
    @MockitoSpyBean
    private AnimeRepository animeRepository;

    @BeforeEach
    void setup() {
        animesList = animeUtils.newListAnimes();

    }

    @Test
    void listAllOrFindByName_ReturnListOfAnime_WhenArgumentIsNull() throws Exception {
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        String response = fileUtils.readRosourceFile("anime/get-anime-null-name-200.json");
        mockMvc.perform(MockMvcRequestBuilders.get(URL)).andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(response));
    }

    @Test
    void listAllOrFindByName_ReturnOneOrMoreAnime_WhenSuccessful() throws Exception {
        var firstAnime = animesList.getFirst();
        var listAnimes = animesList.stream().filter(anime -> anime.getName().equalsIgnoreCase(firstAnime.getName())).toList();
        BDDMockito.when(animeData.getAnimes()).thenReturn(listAnimes);
        String response = fileUtils.readRosourceFile("anime/get-anime-by-name-200.json");
        mockMvc.perform(MockMvcRequestBuilders.get(URL).param("name", firstAnime.getName())).andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(response));
    }

    @Test
    void listAllOrFindByName_ReturnEmptyList_WhenAnimeNotFound() throws Exception {
        String nameNotExist = "x";
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        String response = fileUtils.readRosourceFile("anime/get-anime-x-name-200.json");
        mockMvc.perform(MockMvcRequestBuilders.get(URL).param("name", nameNotExist)).andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(response));
    }

    @Test
    void getAnimeById_ReturnAnime_WhenSuccessful() throws Exception {
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        String response = fileUtils.readRosourceFile("anime/get-anime-by-id-200.json");
        mockMvc.perform(MockMvcRequestBuilders.get(URL + "/{id}", animesList.getFirst().getId())).andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(response));
    }

    @Test
    void getAnimeById_ThrownResponseStatus_WhenAnimeNotFound() throws Exception {
        Long idNotExist = 99L;
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        mockMvc.perform(MockMvcRequestBuilders.get(URL + "/{id}", idNotExist)).andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    void addAnime_CreatedAnime_WhenSuccessful() throws Exception {
        Anime animeSave = animeUtils.newAnimeSave();
        BDDMockito.doReturn(animeSave).when(animeRepository).save(ArgumentMatchers.any());
        String request = fileUtils.readRosourceFile("anime/post-anime-request-200.json");
        String response = fileUtils.readRosourceFile("anime/post-anime-response-201.json");
        mockMvc.perform(MockMvcRequestBuilders.post(URL).content(request).contentType(MediaType.APPLICATION_JSON)).andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.content().json(response));
    }

    @Test
    void deleteAnime_RemoveAnime_WhenSuccessful() throws Exception {
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        mockMvc.perform(MockMvcRequestBuilders.delete(URL + "/{id}", animesList.getFirst().getId())).andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    void deleteAnime_ThrownResponseStatus_WhenAnimeNotFound() throws Exception {
        Long idNotExist = 99L;
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        mockMvc.perform(MockMvcRequestBuilders.delete(URL + "/{id}", idNotExist)).andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    void update_UpdatedAnime_WhenSuccessful() throws Exception {
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        String request = fileUtils.readRosourceFile("anime/put-anime-request-200.json");
        mockMvc.perform(MockMvcRequestBuilders.put(URL).content(request).contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    void update_ThrownResponseStatus_WhenAnimeNotFound() throws Exception {
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        String request = fileUtils.readRosourceFile("anime/put-anime-request-400.json");
        mockMvc.perform(MockMvcRequestBuilders.put(URL).content(request).contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isBadRequest());
    }
}
