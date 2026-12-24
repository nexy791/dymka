package com.ribsky.navigation.features

import android.os.Parcelable
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.navigation.base.Base
import com.ribsky.navigation.base.NavigationWithParams
import kotlinx.parcelize.Parcelize

interface TopDialogsNavigation : NavigationWithParams<FragmentManager, TopDialogsNavigation.Params> {

    @Parcelize
    enum class Type : Parcelable {
        STARS, TESTS
    }

    @Parcelize
    enum class Status: Parcelable {
        UP, DOWN, MORE
    }

    @Parcelize
    data class UserModel(val name: String, val score: Int, val avatar: String, val hasPrem: Boolean) : Parcelable

    @Parcelize
    data class Params(
        val status: Status,
        val type: Type,
        val users: List<UserModel>,
        val onDismiss: () -> Unit,
    ) : Base.Params, Parcelable

}

/** @return false when there is nobody to compare the user with */
fun TopDialogsNavigation.show(
    fragmentManager: FragmentManager,
    status: TopDialogsNavigation.Status,
    type: TopDialogsNavigation.Type,
    users: List<BaseTopModel>,
    onDismiss: () -> Unit = {},
): Boolean {
    if (users.size < 2) return false
    val models = users.map {
        TopDialogsNavigation.UserModel(
            name = it.name,
            score = when (type) {
                TopDialogsNavigation.Type.STARS -> it.starsCount
                TopDialogsNavigation.Type.TESTS -> it.score
            },
            avatar = it.image,
            hasPrem = it.hasPrem
        )
    }
    navigate(fragmentManager, TopDialogsNavigation.Params(status, type, models, onDismiss))
    return true
}

/** After a result: the dialog about the place that was taken or, if there is none, about the next one. */
fun TopDialogsNavigation.showProgress(
    fragment: Fragment,
    type: TopDialogsNavigation.Type,
    getUsersForUp: ((List<BaseTopModel>) -> Unit) -> Unit,
    getUsersForMoreUp: ((List<BaseTopModel>) -> Unit) -> Unit,
    onDismiss: () -> Unit,
) {
    // The screen may be recreated while the users are loaded
    fun show(status: TopDialogsNavigation.Status, users: List<BaseTopModel>, onEmpty: () -> Unit) {
        if (!fragment.isAdded) return
        if (!show(fragment.childFragmentManager, status, type, users, onDismiss)) onEmpty()
    }
    getUsersForUp { users ->
        show(TopDialogsNavigation.Status.UP, users) {
            getUsersForMoreUp { show(TopDialogsNavigation.Status.MORE, it, onDismiss) }
        }
    }
}
