package com.vinidev.alfa.front.beans;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.pixee.security.BoundedLineReader;
import java.io.Serializable;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.protocol.HttpClientContext;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.protocol.HttpContext;
import org.json.JSONObject;

@ManagedBean(name = "SearchBean")
@ViewScoped
public class SearchBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(SearchBean.class.getName());
    private String searchString;
    private String razaoSocial;
    private String cidade;
    private String situacao;
    private String data;
    private String endereco;
    private String telefone;

    @PostConstruct
    public void init() {
        this.searchString = "";
    }

    public String getSearchString() {
        return searchString;
    }

    public void setSearchString(String searchString) {
        this.searchString = searchString;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public void search(String searchString) throws MalformedURLException, IOException {
        LOGGER.log(Level.INFO, "Searching for: {0}", searchString);
        String sanitizedCnpj = searchString == null ? "" : searchString.replaceAll("\\D", "");
        this.searchString = sanitizedCnpj;
        String endpoint = resolveBackendBaseUrl() + "/api-data/" + sanitizedCnpj;

        URL url = new URL(endpoint);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");
        con.setRequestProperty("Accept", "application/json");

        int status = con.getResponseCode();
        if (status == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();
            while ((inputLine = BoundedLineReader.readLine(in, 5_000_000)) != null) {
                content.append(inputLine);
            }

            // Process the JSON API response
            String apiResponse = content.toString();
            if (apiResponse != null && !apiResponse.isEmpty()) {
                LOGGER.log(Level.INFO, "API response: {0}", apiResponse);
                ObjectMapper mapper = new ObjectMapper();
                Company company = mapper.readValue(apiResponse, Company.class);
                setRazaoSocial(company.getRazaoSocial());
                setCidade(company.getCity());
                setSituacao(company.getStatus());
                setData(company.getStatusDate());
                if (company.getCnpj() != null && !company.getCnpj().isEmpty()) {
                    setSearchString(company.getCnpj());
                }
                LOGGER.log(Level.INFO, "Updated properties from JSON: {0}", apiResponse);
            } else {
                // Handle empty or invalid response
                FacesContext.getCurrentInstance().addMessage(
                        null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                "Error", "Invalid response from API"));
            }
        } else {
            // Handle error status code
            FacesContext.getCurrentInstance().addMessage(
                    null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Error", "Failed to call API: " + status));
        }
    }

    public void save() throws IOException {
        CloseableHttpClient client = HttpClientBuilder.create().build();
        HttpPost post = new HttpPost(resolveBackendBaseUrl() + "/api-data/save");

        Company company = new Company();
        company.setRazaoSocial(this.razaoSocial);
        company.setCnpj(this.searchString);
        company.setCity(this.cidade);
        company.setStatus(this.situacao);
        company.setStatusDate(this.data);
        company.setAddress(this.endereco);
        company.setPhone(this.telefone);

        JSONObject json = new JSONObject();
        json.put("cnpj", this.searchString);
        json.put("razaoSocial", this.razaoSocial);
        json.put("city", this.cidade);
        json.put("status", this.situacao);
        json.put("statusDate", this.data);
        json.put("address", this.endereco);
        json.put("phone", this.telefone);

        StringEntity entity = new StringEntity(json.toString());
        LOGGER.log(Level.INFO, "Json enviado: " + json.toString());
        post.setEntity(entity);
        post.setHeader("Accept", "application/json");
        post.setHeader("Content-type", "application/json");

        HttpContext context = HttpClientContext.create();
        CloseableHttpResponse response = client.execute(post, context);

        if (response.getCode() != 200) {
            throw new RuntimeException("Failed : HTTP error code : " + response.getCode());
        }
        FacesContext facesContext = FacesContext.getCurrentInstance();
        FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Sucesso", "Os dados foram salvos com sucesso.");
        facesContext.addMessage(null, message);
    }

    private String resolveBackendBaseUrl() {
        String configuredUrl = System.getenv("BACKEND_BASE_URL");
        if (configuredUrl == null || configuredUrl.isBlank()) {
            configuredUrl = System.getProperty("backend.base.url");
        }
        if (configuredUrl == null || configuredUrl.isBlank()) {
            return "http://localhost:8080";
        }
        return configuredUrl.endsWith("/")
                ? configuredUrl.substring(0, configuredUrl.length() - 1)
                : configuredUrl;
    }
}
