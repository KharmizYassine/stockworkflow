package com.stockflow;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StockFlowApiIntegrationTest {

    @Autowired MockMvc mvc;

    private long createSupplier(String name) throws Exception {
        String body = mvc.perform(post("/api/suppliers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"email\":\"contact@test.com\",\"phone\":\"0600000000\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createProduct(String sku, int quantity, int threshold, long supplierId) throws Exception {
        String body = mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"" + sku + "\",\"name\":\"Produit " + sku + "\",\"price\":99.90,"
                                + "\"quantity\":" + quantity + ",\"minThreshold\":" + threshold
                                + ",\"supplierId\":" + supplierId + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    @Test
    void scenarioCompletStockEtAlerte() throws Exception {
        long supplierId = createSupplier("Acme");
        long productId = createProduct("SKU-IT-1", 10, 5, supplierId);

        // sortie de 6 -> stock = 4 <= seuil 5 -> alerte
        mvc.perform(post("/api/stock-movements").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"type\":\"OUT\",\"quantity\":6,\"reason\":\"Vente\"}"))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/products/low-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].sku", hasItem("SKU-IT-1")));

        // sortie impossible : stock insuffisant
        mvc.perform(post("/api/stock-movements").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"type\":\"OUT\",\"quantity\":100}"))
                .andExpect(status().isConflict());
    }

    @Test
    void receptionDeCommandeAugmenteLeStock() throws Exception {
        long supplierId = createSupplier("Globex");
        long productId = createProduct("SKU-IT-2", 1, 2, supplierId);

        String order = mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"supplierId\":" + supplierId + ",\"productId\":" + productId + ",\"quantity\":20}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        long orderId = ((Number) JsonPath.read(order, "$.id")).longValue();

        mvc.perform(put("/api/orders/" + orderId + "/receive"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RECEIVED"));

        mvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(21));

        // on ne peut pas recevoir deux fois
        mvc.perform(put("/api/orders/" + orderId + "/receive"))
                .andExpect(status().isConflict());
    }

    @Test
    void validationEtErreursHttp() throws Exception {
        mvc.perform(post("/api/suppliers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"pas-un-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        mvc.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rechercheProduitParNom() throws Exception {
        long supplierId = createSupplier("Initech");
        createProduct("SKU-IT-3", 10, 1, supplierId);

        mvc.perform(get("/api/products").param("name", "sku-it-3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].sku", hasItem("SKU-IT-3")));
    }
}
