package com.example.daywell.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.daywell.data.repository.AuthRepository
import com.example.daywell.ui.screens.add.AddActivityScreen
import com.example.daywell.ui.screens.add.AddActivityViewModel
import com.example.daywell.ui.screens.auth.AuthViewModel
import com.example.daywell.ui.screens.auth.LoginScreen
import com.example.daywell.ui.screens.auth.RegisterScreen
import com.example.daywell.ui.screens.auth.SplashScreen
import com.example.daywell.ui.screens.auth.WelcomeScreen
import com.example.daywell.ui.screens.detail.ActivityDetailScreen
import com.example.daywell.ui.screens.detail.ActivityDetailViewModel
import com.example.daywell.ui.screens.home.HomeScreen
import com.example.daywell.ui.screens.home.HomeViewModel
import com.example.daywell.ui.screens.profile.ProfileViewModel
import com.example.daywell.ui.theme.OffWhiteBackground
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NavEntryPoint {
    fun authRepository(): AuthRepository
}

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object AddActivity : Screen("add_activity")
    object ActivityDetail : Screen("activity_detail/{activityId}") {
        fun createRoute(activityId: Int) = "activity_detail/$activityId"
    }
}

@Composable
fun DaywellNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val navEntry = remember(context) {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            NavEntryPoint::class.java
        )
    }
    val authRepository = navEntry.authRepository()

    var showSplash by rememberSaveable { mutableStateOf(true) }
    val initialDestination = remember {
        if (authRepository.isUserLoggedIn()) Screen.Home.route else Screen.Welcome.route
    }

    AnimatedContent(
        targetState = showSplash,
        modifier = modifier
            .fillMaxSize()
            .background(OffWhiteBackground),
        transitionSpec = {
            if (!targetState) {
                (fadeIn(animationSpec = tween(300)) +
                    slideInVertically(animationSpec = tween(300)) { it / 24 })
                    .togetherWith(fadeOut(animationSpec = tween(250)))
            } else {
                fadeIn(animationSpec = tween(250)).togetherWith(fadeOut(animationSpec = tween(250)))
            }
        },
        label = "SplashToAppTransition"
    ) { isSplashVisible ->
        if (isSplashVisible) {
            SplashScreen(
                onSplashFinished = {
                    showSplash = false
                }
            )
        } else {
            NavHost(
                navController = navController,
                startDestination = initialDestination,
                modifier = Modifier
                    .fillMaxSize()
                    .background(OffWhiteBackground)
            ) {
                // Welcome Screen
                composable(
                    route = Screen.Welcome.route,
                    exitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(300)
                        )
                    },
                    popEnterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(300)
                        )
                    }
                ) {
                    WelcomeScreen(
                        onGetStarted = {
                            navController.navigate(Screen.Register.route)
                        },
                        onNavigateToRegister = {
                            navController.navigate(Screen.Register.route)
                        },
                        onNavigateToLogin = {
                            navController.navigate(Screen.Login.route)
                        }
                    )
                }

                // Create Account Screen
                composable(
                    route = Screen.Register.route,
                    enterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(300)
                        )
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(300)
                        )
                    }
                ) {
                    val authViewModel: AuthViewModel = hiltViewModel()
                    RegisterScreen(
                        viewModel = authViewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onNavigateToLogin = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Welcome.route)
                            }
                        },
                        onAuthSuccess = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                    )
                }

                // Login Screen
                composable(
                    route = Screen.Login.route,
                    enterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(300)
                        )
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(300)
                        )
                    }
                ) {
                    val authViewModel: AuthViewModel = hiltViewModel()
                    LoginScreen(
                        viewModel = authViewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onNavigateToRegister = {
                            navController.navigate(Screen.Register.route) {
                                popUpTo(Screen.Welcome.route)
                            }
                        },
                        onAuthSuccess = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                    )
                }

                // Home Screen
                composable(
                    route = Screen.Home.route,
                    exitTransition = {
                        slideOutHorizontally(
                            tween(
                                durationMillis = 280,
                                easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
                            )
                        ) { -it / 4 }
                    },
                    popEnterTransition = {
                        slideInHorizontally(
                            tween(
                                durationMillis = 280,
                                easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
                            )
                        ) { -it / 4 }
                    }
                ) {
                    val homeViewModel: HomeViewModel = hiltViewModel()
                    val profileViewModel: ProfileViewModel = hiltViewModel()
                    HomeScreen(
                        viewModel = homeViewModel,
                        profileViewModel = profileViewModel,
                        onNavigateToDetail = { activityId ->
                            navController.navigate(Screen.ActivityDetail.createRoute(activityId))
                        },
                        onNavigateToAdd = {
                            navController.navigate(Screen.AddActivity.route)
                        },
                        onLogout = {
                            navController.navigate(Screen.Welcome.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                // Activity Detail Screen
                composable(
                    route = Screen.ActivityDetail.route,
                    arguments = listOf(
                        navArgument("activityId") { type = NavType.IntType }
                    ),
                    enterTransition = {
                        slideInHorizontally(
                            tween(
                                durationMillis = 280,
                                easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
                            )
                        ) { it }
                    },
                    exitTransition = {
                        slideOutHorizontally(
                            tween(
                                durationMillis = 280,
                                easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
                            )
                        ) { -it / 4 }
                    },
                    popEnterTransition = {
                        slideInHorizontally(
                            tween(
                                durationMillis = 280,
                                easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
                            )
                        ) { -it / 4 }
                    },
                    popExitTransition = {
                        slideOutHorizontally(
                            tween(
                                durationMillis = 280,
                                easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
                            )
                        ) { it }
                    }
                ) {
                    val detailViewModel: ActivityDetailViewModel = hiltViewModel()
                    ActivityDetailScreen(
                        viewModel = detailViewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // Add Activity Screen
                composable(
                    route = Screen.AddActivity.route,
                    enterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(300)
                        )
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(300)
                        )
                    },
                    popEnterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(300)
                        )
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(300)
                        )
                    }
                ) {
                    val addViewModel: AddActivityViewModel = hiltViewModel()
                    AddActivityScreen(
                        viewModel = addViewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onActivityCreated = { newId ->
                            navController.popBackStack()
                            navController.navigate(Screen.ActivityDetail.createRoute(newId.toInt()))
                        }
                    )
                }
            }
        }
    }
}
