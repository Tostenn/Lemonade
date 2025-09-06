package com.example.lemonade

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lemonade.ui.theme.LemonadeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // active l'affichage plein écran sur les devices récents
        setContent {
            LemonadeTheme {
                LemonadeApp()
            }
        }
    }
}

// fonction composable qui affiche une "étape" (image + texte + bouton)
@Composable
fun LemonadeStep(
    ressourceImage: Painter,           // image à afficher
    ressourceDescriptiion: String,     // description pour l'accessibilité
    ressourceText: String,             // texte à afficher sous l'image
    onClickImage: () -> Unit,          // action déclenchée quand on clique sur l'image
    modifier: Modifier = Modifier
) {
    Column (
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // Le bouton contient l'image et gère le clic
        Button(
            onClick = onClickImage,
            colors = ButtonDefaults.buttonColors(
                containerColor =  Color(0xFFDFFFD6), // fond du bouton
                contentColor = Color.Black // couleur du contenu
            ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Image(
                painter = ressourceImage,
                contentDescription = ressourceDescriptiion // pour TalkBack / accessibilité
            )
        }

        Spacer(modifier = Modifier.height(16.dp)) // espace entre image et texte

        Text(
            text = ressourceText,
            fontSize = 18.sp,
            modifier = Modifier
        )
    }
}

// composable qui orchestre les différentes étapes de l'application
@Composable
fun AllStepsForLemonade(modifier: Modifier = Modifier) {
    Column (modifier = modifier) {
        // état local pour suivre l'étape courante (1..4)
        var steps by remember { mutableStateOf(1) }

        when(steps) {
            1 -> {
                // étape 1 : afficher l'arbre à citron
                LemonadeStep(
                    ressourceImage = painterResource(R.drawable.lemon_tree),
                    ressourceDescriptiion = stringResource(R.string.lemon_tree),
                    ressourceText = stringResource(R.string.one),
                    onClickImage = {steps++} // passe à l'étape suivante au clic
                )
            }

            2 -> {
                // étape 2 : presser le citron un certain nombre de fois aléatoire
                val random by remember(steps) { mutableStateOf((2..4).random()) }
                var click by remember { mutableStateOf(0) }

                LemonadeStep(
                    ressourceImage = painterResource(R.drawable.lemon_squeeze),
                    ressourceDescriptiion = stringResource(R.string.Lemon),
                    ressourceText = stringResource(R.string.two),
                    onClickImage = {
                        // on avance seulement après avoir cliqué suffisamment de fois
                        if (click == random) {
                            steps++
                        }
                        click++
                    }
                )

            }

            3 -> {
                // étape 3 : boire la limonade
                LemonadeStep(
                    ressourceImage = painterResource(R.drawable.lemon_drink),
                    ressourceDescriptiion = stringResource(R.string.glass),
                    ressourceText = stringResource(R.string.three),
                    onClickImage = {steps++}
                )
            }

            4 -> {
                // étape 4 : verre vide, proposer de recommencer
                LemonadeStep(
                    ressourceImage = painterResource(R.drawable.lemon_restart),
                    ressourceDescriptiion = stringResource(R.string.empty),
                    ressourceText = stringResource(R.string.four),
                    onClickImage = {steps++} // retombe ensuite dans 'else' qui remet à 1
                )
            }

            else -> steps = 1 // réinitialisation si valeur inattendue
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun LemonadeApp() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxSize().padding(0.dp, 16.dp),
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFFEB3B), // barre jaune
                    titleContentColor = Color.Black
                )
            )
        }
    ) { innerPadding ->
        // contenu principal centré et prenant en compte la barre supérieure
        AllStepsForLemonade(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // évite que le contenu soit recouvert par la topBar
                .wrapContentSize(Alignment.Center)
        )
    }
}
