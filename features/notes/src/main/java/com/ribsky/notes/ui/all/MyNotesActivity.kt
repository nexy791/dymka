package com.ribsky.notes.ui.all

import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.ui.recycler.limitContentWidth
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.hideKeyboard
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.navigation.features.NotesNavigation
import com.ribsky.notes.adapter.FoundNoteAdapter
import com.ribsky.notes.adapter.NotesTopicAdapter
import com.ribsky.notes.databinding.ActivityMyNotesBinding
import com.ribsky.notes.model.NotesTopic.Companion.search
import com.ribsky.notes.model.NotesTopic.Companion.toShareText
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

/** All notes of the user: by topics, with a search and a button that sends them as a text. */
class MyNotesActivity :
    BaseActivity<MyNotesViewModel, ActivityMyNotesBinding>(ActivityMyNotesBinding::inflate) {

    override val viewModel: MyNotesViewModel by viewModel()
    private val notesNavigation: NotesNavigation by inject()

    private val topicAdapter = NotesTopicAdapter { openTopic(it.id, it.name) }
    private val foundAdapter = FoundNoteAdapter { openTopic(it.topicId, it.topicName) }

    private var isSearchLogged = false

    override fun initView() = with(binding) {
        Analytics.logEvent(Analytics.Event.MY_NOTES_OPEN)
        ivBack.onTap { onBackPressedDispatcher.onBackPressed() }
        ivShare.onTap {
            Analytics.logEvent(Analytics.Event.MY_NOTES_SHARE)
            lifecycleScope.launch { shareNotes(viewModel.topics.toShareText()) }
        }
        recyclerView.layoutManager = LinearLayoutManager(this@MyNotesActivity)
        recyclerView.limitContentWidth()
        recyclerView.adapter = ConcatAdapter(topicAdapter, foundAdapter)
        ivClear.onTap { etSearch.text = null }
        etSearch.doAfterTextChanged { showNotes() }
        etSearch.setOnEditorActionListener { view, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEARCH) hideKeyboard(view)
            true
        }
    }

    override fun initObs() {
        viewModel.status.observeResource(this, onError = {
            binding.progressLoading.isVisible = false
            showErrorDialog(it, viewModel::getNotes)
        }) {
            binding.progressLoading.isVisible = false
            showNotes()
        }
    }

    override fun onResume() {
        super.onResume()
        // A topic may have lost some notes
        viewModel.getNotes()
    }

    private fun showNotes() = with(binding) {
        val isLoaded = viewModel.status.value?.isSuccess == true
        val words = etSearch.text?.toString().orEmpty().trim()
        val isSearch = words.isNotEmpty()
        val topics = viewModel.topics
        val found = topics.search(words)

        if (isSearch && !isSearchLogged) {
            isSearchLogged = true
            Analytics.logEvent(Analytics.Event.MY_NOTES_SEARCH)
        }
        ivClear.isVisible = !etSearch.text.isNullOrEmpty()
        topicAdapter.submitList(if (isSearch) emptyList() else topics)
        foundAdapter.submitList(found)

        cardSearch.isVisible = topics.isNotEmpty()
        ivShare.isVisible = topics.isNotEmpty()
        containerEmpty.isVisible = isLoaded && topics.isEmpty()
        tvNotFound.isVisible = isLoaded && topics.isNotEmpty() && isSearch && found.isEmpty()
    }

    private fun openTopic(id: String, name: String) =
        notesNavigation.navigate(this, NotesNavigation.Params(id, name))
}
