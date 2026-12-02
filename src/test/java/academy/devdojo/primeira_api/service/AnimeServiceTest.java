package academy.devdojo.primeira_api.service;

import academy.devdojo.primeira_api.commons.AnimeUtils;
import academy.devdojo.primeira_api.domain.Anime;
import academy.devdojo.primeira_api.repository.AnimeRepository;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class AnimeServiceTest {
    @InjectMocks
    private AnimeService animeService;
    @Mock
    private AnimeRepository animeRepository;
    private final AnimeUtils animeUtils = new AnimeUtils();
    private List<Anime> animeList = new ArrayList<>();

    @BeforeEach
    void init() {
        animeList = animeUtils.newListAnimes();
    }

    @Test
    void findAll_ReturnListOfAnimes_WhenArgumentIsNull() {
        BDDMockito.when(animeRepository.listAll()).thenReturn(animeList);
        var anime = animeService.findAll(null);
        Assertions.assertThat(anime).isNotNull().hasSameElementsAs(animeList);
    }

    @Test
    void findAll_ReturnEmptyList_WhenAnimeIsNotFound() {
        String notFound = "Not Found";
        BDDMockito.when(animeRepository.findByName(notFound)).thenReturn(Collections.emptyList());
        var anime = animeService.findAll(notFound);
        Assertions.assertThat(anime).isNotNull().isEmpty();
    }

    @Test
    void findAll_ReturnListOfOnlyOneOrMoreAnime_WhenIsFound() {
        var firstAnime = animeList.getFirst();
        var expectedListNameAnimes = animeList.stream().filter(anime -> anime.getName().equals(firstAnime.getName())).toList();
        BDDMockito.when(animeRepository.findByName(firstAnime.getName())).thenReturn(expectedListNameAnimes);
        var anime = animeService.findAll(firstAnime.getName());
        Assertions.assertThat(anime).isNotNull().hasSameElementsAs(expectedListNameAnimes);
    }

    @Test
    void findById_ReturnAnime_WhenSuccessful() {
        var firstAnime = animeList.getFirst();
        BDDMockito.when(animeRepository.findById(firstAnime.getId())).thenReturn(Optional.of(firstAnime));
        var anime = animeService.findByIdOrElseThrow(firstAnime.getId());
        Assertions.assertThat(anime).isEqualTo(firstAnime);
    }

    @Test
    void findById_ThrownResponseStatusException_WhenAnimeNotFound() {
        var firstAnime = animeList.getFirst();
        BDDMockito.when(animeRepository.findById(firstAnime.getId())).thenReturn(Optional.empty());
        Assertions.assertThatException().isThrownBy(() -> animeService.findByIdOrElseThrow(firstAnime.getId())).isInstanceOf(ResponseStatusException.class)
                .withMessageContaining("ID not exists");
    }

    @Test
    void save_CreateNewAnime_WhenSuccessful() {
        var animeSave = animeUtils.newAnimeSave();
        BDDMockito.when(animeRepository.save(animeSave)).thenReturn(animeSave);
        var save = animeService.save(animeSave);
        Assertions.assertThat(save).isEqualTo(animeSave).hasNoNullFieldsOrProperties();
    }

    @Test
    void delete_RemoveAnime_WhenSuccessful() {
        var firstAnime = animeList.getFirst();
        BDDMockito.when(animeRepository.findById(firstAnime.getId())).thenReturn(Optional.of(firstAnime));
        Assertions.assertThatNoException().isThrownBy(() -> animeService.deleteById(firstAnime.getId()));
        BDDMockito.then(animeRepository).should().deleteById(firstAnime);
    }

    @Test
    void delete_ThrownResponseStatusException_WhenAnimeNotFound() {
        var firstAnime = animeList.getFirst();
        BDDMockito.when(animeRepository.findById(firstAnime.getId())).thenReturn(Optional.empty());
        Assertions.assertThatException().isThrownBy(() -> animeService.deleteById(firstAnime.getId())).isInstanceOf(ResponseStatusException.class);
        BDDMockito.then(animeRepository).shouldHaveNoMoreInteractions();
    }

    @Test
    void update_UpdateAnime_WhenSuccessful() {
        String newName = "newName";
        var firstAnime = animeList.getFirst();
        var updateAnime = Anime.builder().id(firstAnime.getId()).name(newName).build();

        BDDMockito.when(animeRepository.findById(firstAnime.getId())).thenReturn(Optional.of(firstAnime));
        Assertions.assertThatNoException().isThrownBy(() -> animeService.update(updateAnime));

        BDDMockito.then(animeRepository).should().update(ArgumentMatchers.argThat(anime -> anime.getId().equals(firstAnime.getId())
                && anime.getName().equals(newName)));
    }

    @Test
    void update_ThrownResponseStatusException_WhenAnimeNotFound() {
        var firstAnime = animeList.getFirst();
        BDDMockito.when(animeRepository.findById(firstAnime.getId())).thenReturn(Optional.empty());
        Assertions.assertThatException().isThrownBy(() -> animeService.update(firstAnime)).isInstanceOf(ResponseStatusException.class);
        BDDMockito.then(animeRepository).shouldHaveNoMoreInteractions();
    }

}

