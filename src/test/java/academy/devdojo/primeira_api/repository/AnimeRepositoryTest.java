package academy.devdojo.primeira_api.repository;

import academy.devdojo.primeira_api.data.AnimeData;
import academy.devdojo.primeira_api.domain.Anime;
import academy.devdojo.primeira_api.service.AnimeService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
@ExtendWith(MockitoExtension.class)
class AnimeRepositoryTest {
    @InjectMocks
    private AnimeRepository animeRepository;
    @Mock
    private AnimeData animeData;
    private List<Anime> animesList = new ArrayList<>();
    @BeforeEach
    void init(){
        animesList.addAll(List.of(new Anime(1L,"Naruto"),new Anime(2L,"Dragon Ball Z")));
    }

    @Test
    void listAll_ReturnListOfAnime_WhenSuccessful() {
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        var listAll = animeRepository.listAll();
        Assertions.assertThat(listAll).isNotNull().hasSize(animesList.size());
    }

    @Test
    void findByName_ReturnAListOfOnlyOneAnime_WhenFoundByName() {
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        var firstExpected = animesList.getFirst();
        var animeByName = animeRepository.findByName(firstExpected.getName());
        Assertions.assertThat(animeByName).isNotNull().contains(firstExpected);
    }
    @Test
    void findByName_ReturnListEmpty_WhenNotFoundByName() {
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        var animeByNameNull = animeRepository.findByName(null);
        Assertions.assertThat(animeByNameNull).isNotNull().isEmpty();
    }
    @Test
    void findById_ReturnAnime_WhenFoundById() {
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        var animeFirstExpected = animesList.getFirst();
        var animeById = animeRepository.findById(animeFirstExpected.getId());
        Assertions.assertThat(animeById).isPresent().contains(animeFirstExpected);
    }

    @Test
    void save_CreatedAnime_WhenSavedSuccessfully() {
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        Anime newAnime = Anime.builder().id(99L).name("New Anime").build();
        Anime save = animeRepository.save(newAnime);
        Assertions.assertThat(save).isEqualTo(newAnime).hasNoNullFieldsOrProperties();
        Optional<Anime> byId = animeRepository.findById(newAnime.getId());
        Assertions.assertThat(byId).isPresent().contains(newAnime);
    }

    @Test
    void deleteById(){
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        Anime animeFirst = animesList.getFirst();
        animeRepository.deleteById(animeFirst);
        Assertions.assertThat(animesList).doesNotContain(animeFirst);
    }

    @Test
    void update() {
        BDDMockito.when(animeData.getAnimes()).thenReturn(animesList);
        Anime newAnime = animesList.getFirst();
        newAnime.setName("New Anime");
        animeRepository.update(newAnime);
        Assertions.assertThat(animesList).contains(newAnime);
        Optional<Anime> animeById = animeRepository.findById(newAnime.getId());
        Assertions.assertThat(animeById).isPresent();
        Assertions.assertThat(animeById.get().getName()).isEqualTo(newAnime.getName());
    }
}