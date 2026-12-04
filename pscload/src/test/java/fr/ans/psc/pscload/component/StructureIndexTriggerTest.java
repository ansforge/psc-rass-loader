/*
 * Copyright © 2022-2024 Agence du Numérique en Santé (ANS) (https://esante.gouv.fr)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package fr.ans.psc.pscload.component;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

class StructureIndexTriggerTest {

    @RegisterExtension
    static WireMockExtension psApi = WireMockExtension.newInstance().options(wireMockConfig().dynamicPort()).build();

    private StructureIndexTrigger trigger(String baseUrl) {
        StructureIndexTrigger trigger = new StructureIndexTrigger();
        ReflectionTestUtils.setField(trigger, "apiBaseUrl", baseUrl);
        return trigger;
    }

    @Test
    @DisplayName("POST /v2/structure/rebuild sur ps-api, 202 → demande acceptée")
    void rebuildAccepted() {
        psApi.stubFor(post(urlEqualTo("/psc-api-maj/api/v2/structure/rebuild"))
                .willReturn(aResponse().withStatus(202)));

        assertTrue(trigger(psApi.baseUrl() + "/psc-api-maj/api").triggerRebuild());
        psApi.verify(1, postRequestedFor(urlEqualTo("/psc-api-maj/api/v2/structure/rebuild")));
    }

    @Test
    @DisplayName("Reconstruction déjà en cours (409) : journalisé, pas d'exception")
    void rebuildAlreadyRunning() {
        psApi.stubFor(post(urlEqualTo("/v2/structure/rebuild")).willReturn(aResponse().withStatus(409)));

        assertFalse(trigger(psApi.baseUrl()).triggerRebuild());
    }

    @Test
    @DisplayName("ps-api injoignable : journalisé, pas d'exception")
    void psApiUnreachable() {
        assertFalse(trigger("http://localhost:1").triggerRebuild());
    }
}
