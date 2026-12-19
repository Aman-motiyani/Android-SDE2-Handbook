package handbook.android.assignments.notes.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import handbook.android.assignments.notes.domain.Note
import handbook.android.assignments.notes.viewmodel.NotesViewModel
import handbook.android.shared.DemoColumn
import handbook.android.shared.id
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun NotesScreen(vm: NotesViewModel = viewModel()) {
    val notes by vm.notes.collectAsStateWithLifecycle()
    val deleted by vm.deleted.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<Note?>(null) }
    var modified by rememberSaveable { mutableStateOf(true) }
    DemoColumn {
        Text("Notes (in-memory store)")
        OutlinedTextField(
            query,
            {
                query = it
                vm.search(it)
            },
            label = { Text("Search") },
        )
        Row {
            Checkbox(
                modified,
                {
                    modified = it
                    vm.sort(it)
                },
            )
            Text("Sort by modified", Modifier.padding(12.dp))
        }
        OutlinedTextField(title, { title = it }, label = { Text("Title") })
        OutlinedTextField(body, { body = it }, label = { Text("Body") })
        Button(
            onClick = {
                vm.save(editing, title, body)
                editing = null
                title = ""
                body = ""
            },
            enabled = title.isNotBlank() || body.isNotBlank(),
        ) {
            Text("Save")
        }
        if (deleted != null) TextButton(onClick = vm::undo) { Text("Undo deletion") }
        notes.forEach { n ->
            Text(n.title)
            Text(n.body)
            Row {
                TextButton(
                    onClick = {
                        editing = n
                        title = n.title
                        body = n.body
                    }
                ) {
                    Text("Edit")
                }
                TextButton(
                    onClick = {
                        vm.delete(n)
                        if (editing?.id == n.id) {
                            editing = null
                            title = ""
                            body = ""
                        }
                    }
                ) {
                    Text("Delete")
                }
            }
        }
    }
}
