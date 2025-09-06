package com.example.myweather

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.myweather.api.NetworkResponse

@Composable
fun WeatherPage(viewModel: WeatherViewModel) {

    var city by remember { mutableStateOf("") }

    val weatherResult = viewModel.weatherResult.observeAsState()

    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = city,
                onValueChange = {
                    city = it
                },
                label = {
                    Text(text = "Search for any location")
                }
            )
            IconButton(onClick = {
                viewModel.getData(city)
                keyboardController?.hide()
            }) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search for any location"
                )
            }
        }

        when(val result = weatherResult.value) {
            is NetworkResponse.Error -> {
                Text(text = result.message)
            }
            NetworkResponse.Loading -> {
                CircularProgressIndicator()
            }
            is NetworkResponse.Success -> {

            }
            null -> {}
        }
    }
}


@SuppressLint("DefaultLocale")
@Composable
fun CityWeather(viewModel: WeatherViewModel) {
    var city by remember { mutableStateOf("") }
    val weatherResult by viewModel.weatherResult.observeAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFF5555), Color(0xFFFF5d50))
                )
            )
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(50.dp),
            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.background),
            shape = RoundedCornerShape(16),
            elevation = CardDefaults.cardElevation(4.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // 🔎 Input
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Enter city name") },
                    modifier = Modifier
                        .padding(horizontal = 10.dp),
                    trailingIcon = {
                        if (city.isNotEmpty()) {
                            Icon(
                                modifier = Modifier.clickable { city = "" },
                                painter = painterResource(R.drawable.outline_close_24),
                                contentDescription = "close"
                            )
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFF5D50),
                        unfocusedBorderColor = Color(0xFFFF5D50),
                        cursorColor = Color(0xFFFF5555)
                    ),
                    shape = RoundedCornerShape(30.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 🔎 Search button
                Button(
                    onClick = {
                        if (city.isNotEmpty()) {
                            viewModel.getData(city)
                            keyboardController?.hide()
                        } else {
                            Toast.makeText(context, "Add city name", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                        .padding(horizontal = 10.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFFF5555), Color(0xFFFF5d50))
                            )
                        ),
                    colors = ButtonDefaults.buttonColors(Color.Transparent)
                ) {
                    Text("Search", fontSize = 20.sp)
                }

                HorizontalDivider(modifier = Modifier.padding(top = 20.dp))

                // 🔎 Handle state from ViewModel
                when (val result = weatherResult) {
                    is NetworkResponse.Loading -> {
                        CircularProgressIndicator(color = Color(0xFFFF5D50))
                    }

                    is NetworkResponse.Error -> {
                        Text(
                            text = result.message,
                            color = Color.Red,
                            fontWeight = Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    is NetworkResponse.Success -> {
                        val weather = result.data
                        val imageUrl =
                            "https://openweathermap.org/img/wn/${weather.weather[0].icon}@2x.png"

                        // 🔎 Weather display
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .background(Color(0xFFFF5D50)),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "Weather Icon",
                                modifier = Modifier.size(100.dp),
                                contentScale = ContentScale.Fit
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${weather.main.temp}°C",
                                    fontSize = 40.sp,
                                    fontWeight = Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = weather.name,
                                    fontSize = 25.sp,
                                    fontWeight = Bold,
                                    color = Color.White
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(bottom = 20.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Humidity: ${weather.main.humidity}%",
                                color = Color(0xFFFF5D50),
                                fontWeight = Bold
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Feels like: ${weather.main.feels_like} °C",
                                color = Color(0xFFFF5D50),
                                fontWeight = Bold
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Wind speed: ${
                                    String.format("%.2f", weather.wind.speed * 3.6)
                                } km/h",
                                color = Color(0xFFFF5D50),
                                fontWeight = Bold
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Condition: ${weather.weather[0].description}",
                                color = Color(0xFFFF5D50),
                                fontWeight = Bold
                            )
                        }
                    }

                    null -> {} // nothing to show initially
                }
            }
        }
    }
}
