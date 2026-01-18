import com.google.gson.Gson;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;

public class ConversorMoneda {
    private static String CLAVE_API = "";
    public TasaDeCambio opcionSeleccionada(int opcion, double monto) {

        //mapea a la opcion de moneda base
        String monedaBase = MenuMaperMoneda.obterMonedaBase(opcion);

        //costruimos una condicion
        if (monedaBase == null) {
            System.out.println("La opcion no es valida");
            return null;
        }

        Properties propiedades = new Properties();
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            propiedades.load(fis);
            CLAVE_API = propiedades.getProperty("api.key");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //construimos la url y el request

        URI direccion = URI.create("https://v6.exchangerate-api.com/v6/"+ CLAVE_API +"/latest/" + monedaBase);
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(direccion)
                .build();

        //creamos nuestro response enviamos la solicitud para tener respuesta
        try {
            HttpResponse<String> response =  client.send(request, HttpResponse.BodyHandlers.ofString());
            //verificar si la respuesta es valida
            if (response.statusCode() != 200) {
                System.out.println("Error al consultar la API: Codigo " + response.statusCode());
                return null;
            }

            //Convierte el JSON en un objeto TasaDeCambio
            TasaDeCambio tasa = new  Gson().fromJson(response.body(), TasaDeCambio.class);

            // verificar que el objeto y sus cambios no sean nulos
            if (tasa == null || !"success".equals(tasa.result()) || tasa.conversion_rates() == null) {
                System.out.println("La API no devolvio datos validos" + response.body());
                return null;
            }
            return tasa;

            //IOException si hay problemas de red (sin internet, timeout, etc.).
            //InterruptedException: si es interrumpido mientras espera la respuesta.
        } catch (IOException  | InterruptedException e ) {
            System.out.println("Error al consultar la API de tipos de cambios: " + e.getMessage());
            e.printStackTrace();
            return null;
        }

    }
}
