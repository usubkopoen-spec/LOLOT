package com.sontoloyo.lolot.ui.upload

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sontoloyo.lolot.R
import com.sontoloyo.lolot.ui.LolotViewModel

@Composable
fun UploadScreen(vm: LolotViewModel, onUploaded: () -> Unit) {
    val context = LocalContext.current
    var picked by remember { mutableStateOf<Uri?>(null) }
    var caption by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) picked = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.upload_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedButton(
            onClick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
            },
            enabled = !saving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.VideoLibrary, contentDescription = null)
            Text(
                text = stringResource(if (picked == null) R.string.upload_pick else R.string.upload_change),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Text(
            text = stringResource(if (picked == null) R.string.upload_none else R.string.upload_selected),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it.take(150) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.upload_caption_hint)) },
            minLines = 3,
            maxLines = 5,
            enabled = !saving
        )

        Button(
            onClick = {
                val uri = picked ?: return@Button
                saving = true
                vm.upload(uri, caption) { ok ->
                    saving = false
                    if (ok) {
                        Toast.makeText(context, R.string.upload_success, Toast.LENGTH_SHORT).show()
                        picked = null
                        caption = ""
                        onUploaded()
                    } else {
                        Toast.makeText(context, R.string.upload_failed, Toast.LENGTH_LONG).show()
                    }
                }
            },
            enabled = picked != null && !saving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(if (saving) R.string.upload_saving else R.string.upload_publish))
        }

        Text(
            text = stringResource(R.string.upload_local_note),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
