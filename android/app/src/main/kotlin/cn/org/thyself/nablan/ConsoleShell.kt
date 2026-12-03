package cn.org.thyself.nablan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.BoxWithConstraints

@Composable
fun ConsoleShell(store: ConsoleStore) {
    var drawerOpen by rememberSaveable { mutableStateOf(false) }
    var about by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = store.selectedEntry != null) { store.selectedEntry = null }
    BackHandler(enabled = drawerOpen) { drawerOpen = false }

    BoxWithConstraints(Modifier.fillMaxSize().background(PaperStage)) {
        val wide = maxWidth >= 840.dp
        Row(Modifier.fillMaxSize()) {
            if (wide) {
                Sidebar(store, Modifier.width(232.dp).fillMaxHeight(), onAbout = { about = true })
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                if (!wide) {
                    Row(
                        Modifier.fillMaxWidth().background(PaperQuiet).padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "目录",
                            modifier = Modifier.clickable { drawerOpen = true }.padding(12.dp),
                            fontWeight = FontWeight.Medium,
                        )
                        Text("纳布兰", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(
                            "关于",
                            modifier = Modifier.clickable { about = true }.padding(12.dp),
                            color = PaperMuted,
                        )
                    }
                }
                SectionBody(store, wide)
            }
        }
        if (!wide && drawerOpen) {
            Row(Modifier.fillMaxSize()) {
                Sidebar(
                    store,
                    Modifier.width(280.dp).fillMaxHeight(),
                    onAbout = {
                        drawerOpen = false
                        about = true
                    },
                    onNavigate = { drawerOpen = false },
                )
                Box(Modifier.weight(1f).fillMaxHeight().background(Color(0x66000000)).clickable { drawerOpen = false })
            }
        }
    }

    if (about) {
        AlertDialog(
            onDismissRequest = { about = false },
            confirmButton = { TextButton(onClick = { about = false }) { Text("关闭", color = PaperInk) } },
            title = {},
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { AboutBody() }
            },
            containerColor = PaperStage,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
        )
    }
}

@Composable
private fun Sidebar(
    store: ConsoleStore,
    modifier: Modifier = Modifier,
    onAbout: () -> Unit = {},
    onNavigate: () -> Unit = {},
) {
    Column(modifier.background(PaperQuiet)) {
        Row(
            Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(painterResource(R.drawable.mark), contentDescription = "纳布兰标志", modifier = Modifier.size(36.dp))
            Column {
                Text("纳布兰", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("控制台", fontSize = 11.sp, color = PaperMuted)
            }
        }
        ConsoleSection.entries.forEach { section ->
            val selected = store.section == section
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(if (selected) PaperIntro else Color.Transparent)
                    .clickable {
                        store.open(section)
                        onNavigate()
                    }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    section.title,
                    color = if (selected) Color.White else PaperInk,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                if (section == ConsoleSection.Mailbox && store.unread > 0) {
                    Text(
                        store.unread.toString(),
                        modifier = Modifier
                            .background(if (selected) Color.White else PaperIntro)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        color = if (selected) PaperIntro else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Column(Modifier.padding(16.dp)) {
            Text(
                if (store.signedIn) store.user?.email ?: "已登录" else "未登录",
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text("www.thyself.org.cn", fontSize = 11.sp, color = PaperMuted)
            Spacer(Modifier.height(8.dp))
            Text(
                "关于纳布兰",
                modifier = Modifier.clickable(onClick = onAbout),
                fontSize = 12.sp,
                color = PaperMuted,
            )
        }
    }
}
