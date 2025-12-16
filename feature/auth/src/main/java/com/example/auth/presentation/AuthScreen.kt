package com.example.auth.presentation

import WhiteFogOverlay
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.component.*
import com.talki.core.ressources.R as Res

@Composable
fun AuthScreen(
    onSignUp: () -> Unit,
    onSignIn: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Horizontal))
            .padding(horizontal = 16.dp)
        ,


    ) {
        Box(Modifier.fillMaxWidth()) {
            DualCarousels(
                topImages = listOf(
                    Res.drawable.carousel1, Res.drawable.carousel2, Res.drawable.carousel3,
                    Res.drawable.carousel4, Res.drawable.carousel5, Res.drawable.carousel6
                ),
                bottomImages = listOf(
                    Res.drawable.carousel1, Res.drawable.carousel2, Res.drawable.carousel3,
                    Res.drawable.carousel4, Res.drawable.carousel5, Res.drawable.carousel6
                ),
                heightEach = 146.dp,
                gap = 8.dp,
                tileCorner = 12.dp,
                topSpeedDpPerSec = 20.dp,
                bottomSpeedDpPerSec = 20.dp
            )

            // overlay on top of the carousels
            WhiteFogOverlay(
                modifier = Modifier
                    .matchParentSize()
                    .padding(horizontal = 0.dp), // align with DualCarousels inner padding
                corner = 0.dp,
                edgeFogWidth = 36.dp,
                verticalFogHeight = 26.dp,
                fogAlpha = 1f
            )
        }

        Column (modifier = Modifier.padding( top = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Column (horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 16.dp)) {
                Text("Join Talki", style = MaterialTheme.typography.headlineMedium)
                Text("Connect, chat, and share in real time. Fast messages, private rooms, group chats, and total privacy.",
                    style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center
                )
                CustomButton(text = "Sign up with email", onClick = { onSignUp() }, modifier = Modifier.padding(top = 8.dp)
                    .fillMaxWidth().height(54.dp).border(1.dp, Color.Gray.copy(alpha = 0.4f), shape = CircleShape),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(Res.drawable.mail2_ic),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )},

                )
            }

            OrDivider(
                text = "OR",
                lineThickness = 1.dp,
                lineColor = Color(0xFFBDBDBD),
                modifier = Modifier.padding(vertical = 8.dp)// optional: exact grey
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                CustomButton(text = "Continue with Google", onClick = {}, modifier = Modifier
                    .fillMaxWidth().height(54.dp).border(1.dp, Color.Gray.copy(alpha = 0.4f), shape = CircleShape),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(Res.drawable.google_ic),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )}
                )
                CustomButton(text = "Continue with Facebook", onClick = {}, modifier = Modifier
                    .fillMaxWidth().height(54.dp).border(1.dp, Color.Gray.copy(alpha = 0.4f), shape = CircleShape),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(Res.drawable.fb_ic),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )}
                )
                CustomButton(text = "Continue with Apple", onClick = {}, modifier = Modifier
                    .fillMaxWidth().height(54.dp).border(1.dp, Color.Gray.copy(alpha = 0.4f), shape = CircleShape),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(Res.drawable.apple_ic),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )},
                    container = Color.Black,
                    textColor = Color.White,
                )
                AuthFooter(
                    onSignIn = { onSignIn() },
                    onTerms = {  },
                    onPrivacy = {  }
                )
            }
        }
    }
}




@Composable
fun AuthFooter(
    onSignIn: () -> Unit,
    onTerms: () -> Unit,
    onPrivacy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            ,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val base = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)

        // --- "Already have an account ? Sign in"
        val signInAnnotated = buildAnnotatedString {
            withStyle(SpanStyle(color = base)) { append("Already have an account ? ") }
            val linkStyle = SpanStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            withLink(
                LinkAnnotation.Clickable(
                    tag = "signin",
                    styles = TextLinkStyles(style = linkStyle),
                    linkInteractionListener = { _ -> onSignIn() } // ✅ use listener
                )
            ) {
                append("Sign in")
            }
        }
        Text(
            text = signInAnnotated,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        // --- "By signing up, you agree to our Terms and Privacy Policy."
        val legalAnnotated = buildAnnotatedString {
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))) {
                append("By signing up, you agree to our ")
            }
            withLink(
                LinkAnnotation.Clickable(
                    tag = "terms",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    ),
                    linkInteractionListener = { _ -> onTerms() }
                )
            ) { append("Terms") }

            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))) {
                append(" and ")
            }

            withLink(
                LinkAnnotation.Clickable(
                    tag = "privacy",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    ),
                    linkInteractionListener = { _ -> onPrivacy() }
                )
            ) { append("Privacy Policy") }

            append(".")
        }
        Text(
            text = legalAnnotated,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )
    }
}