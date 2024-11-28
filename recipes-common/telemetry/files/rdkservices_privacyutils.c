/*
 * If not stated otherwise in this file or this component's Licenses.txt file the
 * following copyright and licenses apply:
 *
 * Copyright 2019 RDK Management
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
*/


#include <stdio.h>
#include <stdbool.h>
#include <stdlib.h>
#include <string.h>
#include <curl/curl.h>
#include <cjson/cJSON.h>

#include "telemetry2_0.h"
#include "t2log_wrapper.h"
#include "persistence.h"

#ifdef LIBSYSWRAPPER_BUILD
#include "secure_wrapper.h"
#endif

#define THUNDER_PRIVACY_MODE "{\"jsonrpc\":\"2.0\",\"id\":\"3\",\"method\": \"org.rdk.System.getPrivacyMode\" }"
#define JSONRPC_URL    "http://127.0.0.1:9998/jsonrpc"
#define WPEFRAMEWORKSECURITYUTILITY     "/usr/bin/WPEFrameworkSecurityUtility"
#define DEFAULT_PRIVACY_MODE "SHARE"


struct Memory_thunder_curl {
    char *response;
    size_t size;
};

static bool THUNDER_FETCH = true;
static char* PRIVACY_STATE = NULL;

// This is used to fetch the security token from WPEFRAMEWORKSECURITYUTILITY binary
// it returns a Nll string if there is error fetching the value/it will return token
static char* getSecurityTokenFromWPE(){
    T2Debug("%s ++in\n", __FUNCTION__);
    FILE *fp;
    char pSecurityOutput[256] = {0};
    char *returnToken = NULL;
    #ifdef LIBSYSWRAPPER_BUILD
    fp =  v_secure_popen( "r", WPEFRAMEWORKSECURITYUTILITY );
    #else
    fp = popen(WPEFRAMEWORKSECURITYUTILITY, "r");
    #endif
    if(fp){
        if (fgets(pSecurityOutput, 256, fp) != NULL) {
            cJSON* root = cJSON_Parse(pSecurityOutput);
            if (root) {
                cJSON *res = cJSON_GetObjectItem(root, "success");
                if(cJSON_IsTrue(res) == 1) {
                    cJSON* token = cJSON_GetObjectItem(root, "token");
                    if (token != NULL && token->type == cJSON_String && token->valuestring != NULL) {
                        T2Info("Token has been fetched successfully\n");
                        returnToken = strdup(token->valuestring);
                    }
                }
            }
            else
                T2Error("Failed to fetch valid token \n");
            cJSON_Delete(root);
        }
        else
            T2Error("Error in reading %s output\n", WPEFRAMEWORKSECURITYUTILITY);
    }
    else
        T2Error("Error in executing %s\n", WPEFRAMEWORKSECURITYUTILITY);

    #ifdef LIBSYSWRAPPER_BUILD
    int status = v_secure_pclose(fp);
    #else
    int status = pclose(fp);
    #endif
    if (status == -1) {
        T2Error("Error in closing the pipe\n");
    }
    T2Debug("%s --out\n", __FUNCTION__);
    return returnToken;
}

//Helper function for the curl
static size_t WriteCallback(void *contents, size_t size, size_t nmemb, void *userp) {
    size_t totalSize = size * nmemb;
    struct Memory_thunder_curl *mem = (struct Memory_thunder_curl *)userp;

    char *ptr = realloc(mem->response, mem->size + totalSize + 1);
    if(ptr == NULL) {
        T2Error("Error Allocating memory in malloc in %s at %d\n",__FUNCTION__, __LINE__);
        return 0;
    }

    mem->response = ptr;
    memcpy(&(mem->response[mem->size]), contents, totalSize);
    mem->size += totalSize;
    mem->response[mem->size] = '\0';

    return totalSize;
}

// This function is used to communicate with rdkservices/Thunder to fetch the privacy mode
// it will return NULL if there is an error else in ideal case it will return SHARE / DO_NOT_SHARE

static char* getPrivacymodeThunder(){
    T2Debug("%s ++in\n", __FUNCTION__);
    char *tokenkey = NULL;
    char *privacyMode = NULL;
    char *token=NULL;

    struct Memory_thunder_curl chunk = {0};
    struct curl_slist *list = NULL;

    CURL *curl = curl_easy_init();
    if(curl){
        tokenkey = getSecurityTokenFromWPE();

        if(tokenkey){
            size_t token_len = strlen("Authorization: Bearer ") + strlen(tokenkey) + 1;
            char *token = malloc(token_len);
            if(token){
                snprintf(token, token_len, "Authorization: Bearer %s", tokenkey);
                list = curl_slist_append(list, token);
            }
            else{
                T2Error("Error Allocating memory in malloc in %s at %d\n",__FUNCTION__, __LINE__);
            }
        }

        list = curl_slist_append(list, "Content-Type: application/json");
        if(curl_easy_setopt(curl, CURLOPT_HTTPHEADER, list) != CURLE_OK){
            T2Error("CURL Failed to set HTTP headers\n");
            goto clean_thunder_curl;
        }
        if(curl_easy_setopt(curl, CURLOPT_POST, 1L) != CURLE_OK){
            T2Error("CURL Failed to set HTTP POST \n");
            goto clean_thunder_curl;
        }
        if(curl_easy_setopt(curl, CURLOPT_POSTFIELDS, THUNDER_PRIVACY_MODE) != CURLE_OK){
           T2Error("CURL setup failed for CURLOPT_POSTFIELDS\n");
           goto clean_thunder_curl;
        }
        if(curl_easy_setopt(curl, CURLOPT_WRITEFUNCTION, WriteCallback) != CURLE_OK){
            T2Error("CURL setup failed for CURLOPT_WRITEDATA\n");
            goto clean_thunder_curl;
        }
        if(curl_easy_setopt(curl, CURLOPT_WRITEDATA, (void *)&chunk) != CURLE_OK){
            T2Error("CURL setup failed for CURLOPT_WRITEDATA\n");
            goto clean_thunder_curl;
        }

        if(curl_easy_setopt(curl, CURLOPT_URL, JSONRPC_URL) != CURLE_OK){
            T2Error("CURL setup failed for CURLOPT_URL\n");
            goto clean_thunder_curl;
        }
        if(curl_easy_setopt(curl, CURLOPT_CONNECTTIMEOUT, 5) != CURLE_OK){
            T2Error("CURL setup failed for CURLOPT_CONNECTTIMEOUT\n");
            goto clean_thunder_curl;
        }
        CURLcode res = curl_easy_perform(curl);
        if (res == CURLE_OK) {
            long http_code = 0;
            curl_easy_getinfo(curl, CURLINFO_RESPONSE_CODE, &http_code);
            T2Debug("HTTP Response code: %ld\n", http_code);
            if(chunk.response){
                cJSON *root = cJSON_Parse(chunk.response);
                if (root) {
                    cJSON *result = cJSON_GetObjectItem(root, "result");
                    if (result) {
                        cJSON *privacy = cJSON_GetObjectItem(result, "privacyMode");
                        if (privacy) {
                            privacyMode = strdup(privacy->valuestring);
                            T2Info("Privacy Mode: %s\n", privacyMode);
                            THUNDER_FETCH = false;
                        }
                    }
                    cJSON_Delete(root);
                }
            }
        }
        else {
            T2Error("CURL failed to perform error code = %d\n", res);
        }
    }
    else {
        T2Error("CURL failed to initialize\n");
    }

clean_thunder_curl:
    if(chunk.response)
        free(chunk.response);
    if(tokenkey)
        free(tokenkey);
    if(curl)
        curl_easy_cleanup(curl);
    if(list)
        curl_slist_free_all(list);
    if(token)
        free(token);

    T2Debug("%s --out\n", __FUNCTION__);
    return privacyMode;

}

// This Function is used to set the privacyMode and save the value to persistant storage

T2ERROR setPrivacyMode(char* data){
    T2Debug("%s ++in\n", __FUNCTION__);
    if(data){
        T2Info("Privacy Mode is %s\n", data);
        if(PRIVACY_STATE){
            free(PRIVACY_STATE);
            PRIVACY_STATE = NULL;
        }
        PRIVACY_STATE = strdup(data);
        THUNDER_FETCH = false;
        if(savePrivacyModeToPersistentFolder(data) != T2ERROR_FAILURE){
            T2Debug("savePrivacyModeToPersistentFolder is successful\n");
            T2Debug("%s --out\n", __FUNCTION__);
            return T2ERROR_SUCCESS;
        }
        else
            T2Error("savePrivacyModeToPersistentFolder failed have set the local cache \n");
        T2Debug("%s --out\n", __FUNCTION__);
        return T2ERROR_SUCCESS;
    }
    T2Debug("%s --out\n", __FUNCTION__);
    return T2ERROR_FAILURE;

}

// This Function is used to get the privacyMode
// First Preference Local cache PRIVACY_STATE
// Next Preference contacts Rdkservices to fetch the value
// Finally we will try to get the data from the persistant storage it will return SHARE on ERROR

void getPrivacyMode(char** privMode){
    T2Debug("%s ++in\n", __FUNCTION__);
    if(PRIVACY_STATE){
        *privMode = strdup(PRIVACY_STATE);
        T2Debug("%s --out\n", __FUNCTION__);
        return;
    }else{
        T2Info("cache PRIVACY_STATE is Empty fetch from Thunder\n");
        char *thunder_privacy = getPrivacymodeThunder();
        if(thunder_privacy){
            *privMode = strdup(thunder_privacy);
            setPrivacyMode(thunder_privacy);
            if(thunder_privacy)
                free(thunder_privacy);
            T2Debug("%s --out\n", __FUNCTION__);
            return;
        }
    }
    if(getPrivacyModeFromPersistentFolder(privMode) == T2ERROR_FAILURE || *privMode == NULL){
        T2Warning("Error fetching the  privacymode value from persistent folder using Default : %s\n",DEFAULT_PRIVACY_MODE);
        *privMode = strdup(DEFAULT_PRIVACY_MODE);
    }
    T2Debug("%s --out\n", __FUNCTION__);
    return;
}

