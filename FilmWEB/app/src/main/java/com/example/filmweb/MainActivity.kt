package com.example.filmweb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.test.filter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
//import androidx.wear.compose.foundation.weight
import com.example.filmweb.ui.theme.FilmWEBTheme

data class Movie(
    val id: Int,
    val title: String,
    val year: String,
    val description: String,
    var rating: Int = 0,
    var isWatched: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FilmWEBTheme {
                FilmWebApp()
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@androidx.compose.runtime.Composable
fun FilmWebApp() {

    var searchQuery by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var myMovies = androidx.compose.runtime.remember { mutableStateListOf<Movie>() }
    var selectedMovie by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Movie?>(null) }
    var currentScreen by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("home") } 

    androidx.compose.material3.Scaffold(
        topBar = {
            androidx.compose.material3.CenterAlignedTopAppBar(
                title = { androidx.compose.material3.Text("FilmWEB Mobile") },
                navigationIcon = {
                    if (currentScreen != "home") {
                        androidx.compose.material3.IconButton(onClick = { currentScreen = "home"; selectedMovie = null }) {
                            androidx.compose.material3.Icon(Icons.Default.ArrowBack, contentDescription = "Powrót")
                        }
                    }
                },
                actions = {
                    if (currentScreen == "home") {
                        androidx.compose.material3.IconButton(onClick = { currentScreen = "search" }) {
                            androidx.compose.material3.Icon(Icons.Default.Search, contentDescription = "Szukaj")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        androidx.compose.material3.Surface(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                "home" -> HomeScreen(myMovies) { movie ->
                    selectedMovie = movie
                    currentScreen = "details"
                }
                "search" -> SearchScreen(onMovieAdd = { movie ->
                    if (!myMovies.any { it.id == movie.id }) {
                        myMovies.add(movie)
                    }
                    currentScreen = "home"
                })
                "details" -> selectedMovie?.let { movie ->
                    DetailsScreen(movie, onRatingChanged = { newRating ->
                        movie.rating = newRating
                        movie.isWatched = true
                    })
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun HomeScreen(movies: List<Movie>, onMovieClick: (Movie) -> Unit) {
    if (movies.isEmpty()) {
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Text("Twoja lista jest pusta. Dodaj filmy lupką!", color = Color.Gray)
        }
    } else {
        LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
            item { androidx.compose.material3.Text("Moje Filmy", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            items(movies) { movie ->
                androidx.compose.material3.Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { onMovieClick(movie) }
                ) {
                    androidx.compose.foundation.layout.Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                            androidx.compose.material3.Text(movie.title, fontWeight = FontWeight.Bold)
                            androidx.compose.material3.Text(if (movie.isWatched) "Obejrzane" else "Do obejrzenia", fontSize = 12.sp)
                        }
                        if (movie.rating > 0) {
                            androidx.compose.material3.Text("⭐ ${movie.rating}/5", color = Color(0xFFFFB300))
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun SearchScreen(onMovieAdd: (Movie) -> Unit) {
    var query by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }


    val internetMovies = listOf(
        Movie(1, "Incepcja", "2010", "Złodziej wykrada sekrety z ludzkich snów."),
        Movie(2, "Mroczny Paweł", "2008", "Batman walczy z Jokerem w Gotham City."),
        Movie(3, "Interstellar", "2014", "Grupa astronautów podróżuje przez tunel czasoprzestrzenny."),
        Movie(4, "Pulp Fiction", "1994", "Przeplatające się historie ze świata przestępczego.")
    )

    val results = internetMovies.filter { it.title.contains(query, ignoreCase = true) }

    androidx.compose.foundation.layout.Column(Modifier.fillMaxSize().padding(16.dp)) {
        androidx.compose.material3.OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { androidx.compose.material3.Text("Wyszukaj film w sieci...") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Search, null) }
        )

        androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(results) { movie ->
                androidx.compose.material3.ListItem(
                    headlineContent = { androidx.compose.material3.Text(movie.title) },
                    supportingContent = { androidx.compose.material3.Text(movie.year) },
                    trailingContent = {
                        androidx.compose.material3.Button(onClick = { onMovieAdd(movie) }) {
                            androidx.compose.material3.Text("Dodaj")
                        }
                    }
                )
                androidx.compose.material3.HorizontalDivider()
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun DetailsScreen(movie: Movie, onRatingChanged: (Int) -> Unit) {
    var userRating by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(movie.rating) }

    androidx.compose.foundation.layout.Column(Modifier.fillMaxSize().padding(16.dp)) {
        androidx.compose.material3.Text(movie.title, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        androidx.compose.material3.Text(movie.year, fontSize = 18.sp, color = Color.Gray)
        androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
        androidx.compose.material3.Text("Opis filmu:", fontWeight = FontWeight.Bold)
        androidx.compose.material3.Text(movie.description)

        androidx.compose.foundation.layout.Spacer(Modifier.height(32.dp))
        androidx.compose.material3.Text("Twoja ocena:", fontWeight = FontWeight.Bold)

        androidx.compose.foundation.layout.Row {
            for (i in 1..5) {
                androidx.compose.material3.IconButton(onClick = {
                    userRating = i
                    onRatingChanged(i)
                }) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (i <= userRating) Color(0xFFFFB300) else Color.LightGray
                    )
                }
            }
        }

        if (userRating > 0) {
            androidx.compose.material3.Text("Oceniono na $userRating/5!", color = Color.Green, fontWeight = FontWeight.Bold)
        }
    }
}