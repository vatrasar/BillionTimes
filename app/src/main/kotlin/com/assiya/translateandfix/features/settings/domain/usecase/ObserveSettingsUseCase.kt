package com.assiya.translateandfix.features.settings.domain.usecase

import com.assiya.translateandfix.core.domain.model.AppSettings
import com.assiya.translateandfix.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Observes the persisted application settings stream.
 *
 * Invoked by: SettingsViewModel.
 */
class ObserveSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {

    operator fun invoke(): Flow<AppSettings> = settingsRepository.observeSettings()
}
