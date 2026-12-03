package academy.devdojo.primeira_api.controller;

import academy.devdojo.primeira_api.commons.FileUtils;
import academy.devdojo.primeira_api.commons.ProducersUtils;
import academy.devdojo.primeira_api.config.ConnectionConfiguration;
import academy.devdojo.primeira_api.data.ProducerData;
import academy.devdojo.primeira_api.domain.Producer;
import academy.devdojo.primeira_api.mapper.ProducerMapperImpl;
import academy.devdojo.primeira_api.repository.ProducerRepository;
import academy.devdojo.primeira_api.service.ProducerService;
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
import java.util.Collections;
import java.util.List;

@WebMvcTest(ProducerController.class)
@Import({ProducerMapperImpl.class, ProducerService.class, ProducerRepository.class, FileUtils.class, ProducersUtils.class, ConnectionConfiguration.class})
public class ProducerControllerTest {
    private static final String URL = "/v1/producers";

    @Autowired
    private FileUtils fileUtils;
    @Autowired
    private ProducersUtils producersUtils;
    @Autowired
    private MockMvc mockMvc;
    @MockitoSpyBean
    private ProducerRepository producerRepository;
    @MockitoBean
    private ProducerData producerData;
    private List<Producer> producersList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        producersList = producersUtils.newListProducers();
    }

    @Test
    void listAllOrFindByName_ReturnListProducers_WhenArgumentIsNull() throws Exception {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        var file = fileUtils.readRosourceFile("producer/get-producer-null-name-200.json");
        mockMvc.perform(MockMvcRequestBuilders.get(URL))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(file));
    }

    @Test
    void listAllOrFindByName_ReturnOneOrMoreProducers_WhenSuccessful() throws Exception {
        Producer firstProducer = producersList.getFirst();
        var expetedList = producersList.stream().filter(producer -> producer.getName().equals(firstProducer.getName())).toList();
        BDDMockito.when(producerData.getProducers()).thenReturn(expetedList);

        var file = fileUtils.readRosourceFile("producer/get-producer-by-name-200.json");
        mockMvc.perform(MockMvcRequestBuilders.get(URL).param("name", firstProducer.getName()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(file));
    }

    @Test
    void listAllOrFindByName_ReturnEmptyList_WhenProducerNotFound() throws Exception {
        String name = "x";
        BDDMockito.when(producerData.getProducers()).thenReturn(Collections.emptyList());

        var file = fileUtils.readRosourceFile("producer/get-producer-x-name-200.json");
        mockMvc.perform(MockMvcRequestBuilders.get(URL).param("name", name))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(file));
    }

    @Test
    void findById_ReturnProducer_WhenSuccessful() throws Exception {
        Long id = producersList.getFirst().getId();
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);

        var file = fileUtils.readRosourceFile("producer/get-producer-by-id-200.json");
        mockMvc.perform(MockMvcRequestBuilders.get(URL + "/{id}", id))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(file));
    }

    @Test
    void findById_ThrownResponseStatusException_WhenProducerNotFound() throws Exception {
        Long id = 99L;
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        mockMvc.perform(MockMvcRequestBuilders.get(URL + "/{id}", id))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    void save_CreatedProducer_WhenSuccessful() throws Exception {
        //var producerSave = producersUtils.newProducerSave(); fazer spyBean para caso eu não saber o proximo id criado ou ser preciso creatAt
        var producerSave = producersUtils.newProducerSave();
        BDDMockito.doReturn(producerSave).when(producerRepository).save(ArgumentMatchers.any());
        var request = fileUtils.readRosourceFile("producer/post-request-producer-200.json");
        var response = fileUtils.readRosourceFile("producer/post-response-producer-201.json");
        mockMvc.perform(MockMvcRequestBuilders.post(URL).content(request).contentType(MediaType.APPLICATION_JSON).header("tutorial-api-key", "v1"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.content().json(response));
    }

    @Test
    void update_UpdatedProducer_WhenSuccessful() throws Exception {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        var request = fileUtils.readRosourceFile("producer/put-request-producer-200.json");
        mockMvc.perform(MockMvcRequestBuilders.put(URL).content(request).contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNoContent());

    }

    @Test
    void update_ThrownResponseStatusException_WhenProducerNotFound() throws Exception {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        var request = fileUtils.readRosourceFile("producer/put-request-producer-404.json");
        mockMvc.perform(MockMvcRequestBuilders.put(URL).content(request).contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest());

    }

    @Test
    void delete_RemoveProducer_WhenSuccessful() throws Exception {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        mockMvc.perform(MockMvcRequestBuilders.delete(URL + "/{id}", producersList.getFirst().getId()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNoContent());

    }

    @Test
    void delete_ThrownResponseStatusException_WhenProducerNotFound() throws Exception {
        Long idNotExist = 99L;
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        mockMvc.perform(MockMvcRequestBuilders.delete(URL + "/{id}", idNotExist))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest());

    }


}
