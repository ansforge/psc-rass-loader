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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import lombok.extern.slf4j.Slf4j;

/**
 * Demande à psc-ps-api de reconstruire la collection {@code structure} (index de l'API PM) à partir de
 * {@code ps}. Appelé en fin de chargement ; ps-api répond tout de suite (202) et reconstruit en tâche de fond.
 * Un échec est seulement journalisé : il ne doit pas faire échouer le chargement.
 */
@Slf4j
@Component
public class StructureIndexTrigger {

    static final String REBUILD_PATH = "/v2/structure/rebuild";

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${api.base.url}")
    private String apiBaseUrl;

    /**
     * @return true si ps-api a accepté la demande
     */
    public boolean triggerRebuild() {
        String url = apiBaseUrl + REBUILD_PATH;
        try {
            restTemplate.execute(url, HttpMethod.POST, null, null);
            log.info("Reconstruction de la collection structure demandée à ps-api");
            return true;
        } catch (RestClientException e) {
            log.warn("Reconstruction de la collection structure non lancée ({}) : {}", url, e.getMessage());
            return false;
        }
    }
}
