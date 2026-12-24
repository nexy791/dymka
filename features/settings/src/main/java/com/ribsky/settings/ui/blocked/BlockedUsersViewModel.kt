package com.ribsky.settings.ui.blocked

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.ribsky.domain.model.moderation.BlockedUserModel
import com.ribsky.domain.usecase.moderation.ModerationInteractor

class BlockedUsersViewModel(
    private val moderationInteractor: ModerationInteractor,
) : ViewModel() {

    val blockedUsers: LiveData<List<BlockedUserModel>> = moderationInteractor.blockedUsers.asLiveData()

    fun unblock(user: BlockedUserModel) = moderationInteractor.unblockUser(user.uid)
}
