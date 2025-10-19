package software.ulpgc.kata2.io;

import software.ulpgc.kata2.model.Movie;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;

public class RemoteMovieLoader {
    private static final String RemoteURL = "https://datasets.imdbws.com/title.basics.tsv.gz";
    private static final int BufferSize = 65536;

    @Override
    public List<Movie> loadAll() {
        try {
            return loadAllFrom(new URL(RemoteURL));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Movie> loadAllFrom(URL url) throws IOException {
        return loadAllFrom(url.openConnection());
   }

   private List<Movie> loadAllFrom(URLConnection connection) throws IOException {
        try (InputStream is = new GZIPInputStream(new BufferedInputStream(connection.getInputStream(), BufferSize))) {
            return loadAllFrom(is);
        }
   }

   private List<Movie> loadAllFrom(InputStream inputStream) throws IOException {
        return loadFrom(new BufferedInputStream(new inputStreamReader(inputStream)));
   }

    private List<Movie> loadFrom(BufferedReader reader) throws IOException {
        List<Movie> movies = new ArrayList<>();
        TsvMovieParser parser = new TsvMovieParser();
        reader.readLine();
        while (true){
            String line = reader.readLine();
            if (line == null) break;
            System.out.println(line);
            movies.add(parser.from(line));
        }
        return movies;
    }
}
