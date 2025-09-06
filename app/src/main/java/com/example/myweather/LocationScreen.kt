package com.example.myweather

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.myweather.api.NetworkResponse
import com.google.android.gms.location.LocationServices

@SuppressLint("DefaultLocale")
@Composable
fun LocationScreen(navController: NavController, context: Context, viewModel: WeatherViewModel) {
    val locationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val locationState = remember { mutableStateOf<Pair<Double, Double>?>(null) }
    val weatherResult by viewModel.weatherResult.observeAsState()

    LaunchedEffect(Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            locationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    locationState.value = Pair(location.latitude, location.longitude)
                    viewModel.getLocationData(lat = "${location.latitude}", lon = "${location.longitude}")
                }
            }
        }
    }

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

            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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
                            .padding(50.dp)
                            .padding(vertical = 50.dp),
                        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.background),
                        shape = RoundedCornerShape(16),
                        elevation = CardDefaults.cardElevation(4.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .background(color = Color(0xFFFF5D50)),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val imageUrl =
                                    "https://openweathermap.org/img/wn/${weather.weather[0].icon}@2x.png"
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
                            HorizontalDivider(
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp)
                                    .padding(top = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Humidity: ${weather.main.humidity}%",
                                    color = Color(0xFFFF5D50),
                                    fontWeight = Bold
                                )
                                Spacer(
                                    modifier = Modifier.height(20.dp)
                                )
                                Text(
                                    text = "Feels_like: ${weather.main.feels_like} °C",
                                    color = Color(0xFFFF5D50),
                                    fontWeight = Bold
                                )
                                Spacer(
                                    modifier = Modifier.height(20.dp)
                                )
                                Text(
                                    text = "Wind-speed: ${
                                        String.format(
                                            "%.2f",
                                            weather.wind.speed.times(3.6)
                                        )
                                    } km/h",
                                    color = Color(0xFFFF5D50),
                                    fontWeight = Bold
                                )
                                Spacer(
                                    modifier = Modifier.height(20.dp)
                                )
                                Text(
                                    text = "Condition: ${weather.weather[0].description}",
                                    color = Color(0xFFFF5D50),
                                    fontWeight = Bold
                                )
                                Spacer(
                                    modifier = Modifier.height(70.dp)
                                )
                                Button(
                                    onClick = {
                                        navController.navigate("city")
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(55.dp)
                                        .padding(horizontal = 10.dp)
                                        .clip(RoundedCornerShape(25.dp))
                                        .background(
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFFFF5555),
                                                    Color(0xFFFF5d50)
                                                )
                                            )
                                        ),
                                    colors = ButtonDefaults.buttonColors(
                                        Color.Transparent
                                    )
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.outline_search_24),
                                        contentDescription = "search"
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "City Weather",
                                        fontSize = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        null -> {}
    }
}