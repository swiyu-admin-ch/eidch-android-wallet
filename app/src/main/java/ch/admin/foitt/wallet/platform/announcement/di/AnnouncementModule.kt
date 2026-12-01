package ch.admin.foitt.wallet.platform.announcement.di

import ch.admin.foitt.wallet.platform.announcement.data.repository.AnnouncementStateRepositoryImpl
import ch.admin.foitt.wallet.platform.announcement.domain.model.Announcement
import ch.admin.foitt.wallet.platform.announcement.domain.model.announcements
import ch.admin.foitt.wallet.platform.announcement.domain.repository.AnnouncementStateRepository
import ch.admin.foitt.wallet.platform.announcement.domain.usecase.DismissAnnouncement
import ch.admin.foitt.wallet.platform.announcement.domain.usecase.GetVisibleAnnouncementsFlow
import ch.admin.foitt.wallet.platform.announcement.domain.usecase.implementation.DismissAnnouncementImpl
import ch.admin.foitt.wallet.platform.announcement.domain.usecase.implementation.GetVisibleAnnouncementsFlowImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent

@Module
@InstallIn(ActivityRetainedComponent::class)
internal interface AnnouncementModule {
    @Binds
    fun bindAnnouncementStateRepository(
        repo: AnnouncementStateRepositoryImpl
    ): AnnouncementStateRepository

    @Binds
    fun bindGetVisibleAnnouncementsFlow(
        useCase: GetVisibleAnnouncementsFlowImpl
    ): GetVisibleAnnouncementsFlow

    @Binds
    fun bindDismissAnnouncement(
        useCase: DismissAnnouncementImpl
    ): DismissAnnouncement

    companion object {
        @Provides
        fun provideAnnouncements(): List<Announcement> = announcements
    }
}
