package com.hydratrack.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hydratrack.HydraTrackApp

object AppViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(app().container.authRepository)
        }
        initializer {
            HomeViewModel(
                app().container.userRepository,
                app().container.waterRepository,
                app().container.groupRepository,
                app(),
            )
        }
        initializer {
            AddWaterViewModel(app().container.waterRepository, app())
        }
        initializer {
            GroupsViewModel(app().container.groupRepository)
        }
        initializer {
            GroupFeedViewModel(app().container.groupRepository)
        }
        initializer {
            CommentsViewModel(app().container.groupRepository)
        }
        initializer {
            ChallengesViewModel(app().container.userRepository)
        }
        initializer {
            RankingViewModel(app().container.groupRepository)
        }
        initializer {
            ProfileViewModel(
                app().container.authRepository,
                app().container.userRepository,
                app().container.tokenManager,
            )
        }
        initializer {
            HistoryViewModel(
                app().container.waterRepository,
                app().container.userRepository,
            )
        }
    }

    private fun CreationExtras.app(): HydraTrackApp =
        (this[AndroidViewModelFactory.APPLICATION_KEY] as HydraTrackApp)
}
