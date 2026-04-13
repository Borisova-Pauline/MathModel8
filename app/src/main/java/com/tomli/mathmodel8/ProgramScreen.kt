package com.tomli.mathmodel8

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun ProgramScreen(){
    val context = LocalContext.current
    val step = remember { mutableStateOf(Steps.EnterVerticesNumber) }
    val vertices = remember { mutableStateOf("") }
    val verticesNumber = remember { mutableStateOf(0) }
    val matrix = remember { mutableStateOf<SnapshotStateList<SnapshotStateList<Boolean>>?>(null) }
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(modifier=Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 20.dp)) {
            when(step.value){
                Steps.EnterVerticesNumber ->{
                    Text(text="Введите количество вершин в графе")
                    OutlinedTextField(value = vertices.value, onValueChange = {n-> vertices.value=n})
                    TextButton(onClick = {
                        if(vertices.value!=""){
                            try{
                                verticesNumber.value= vertices.value.toInt()
                                if(verticesNumber.value>0){
                                    step.value=Steps.FillMatrix
                                }else{
                                    Toast.makeText(context, "Введите целое число", Toast.LENGTH_LONG).show()
                                }
                            }catch (e: Exception){
                                Toast.makeText(context, "Введите целое число", Toast.LENGTH_LONG).show()
                            }
                        }else{
                            Toast.makeText(context, "Введите целое число", Toast.LENGTH_LONG).show()
                        }
                    }) {
                        Text(text="Далее")
                    }
                }
                Steps.FillMatrix -> {
                    TextButton(onClick = {
                        step.value=Steps.EnterVerticesNumber
                        matrix.value = null
                    }) {
                        Text(text="Вернуться")
                    }
                    matrix.value = remember{ mutableStateListOf<SnapshotStateList<Boolean>>().apply {
                        repeat(verticesNumber.value){
                            add(mutableStateListOf<Boolean>().apply {
                                repeat(verticesNumber.value){add(false)}
                            })
                        }
                    }}
                    Row(modifier=Modifier.fillMaxWidth()){
                        Spacer(modifier = Modifier.weight(1f))
                        for(i in 0..<verticesNumber.value){
                            Text(text=(i+1).toString(), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        }
                    }
                    for(i in 0..<verticesNumber.value){
                        Row(modifier=Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(text=(i+1).toString(), modifier = Modifier.weight(1f))
                            for(j in 0..<verticesNumber.value){
                                Checkbox(checked = matrix.value!![i][j], onCheckedChange = {newV->matrix.value!![i][j]=newV},
                                    modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    TextButton(onClick = {
                        step.value=Steps.CountingResults
                    }) {
                        Text(text="Далее")
                    }
                }
                Steps.CountingResults->{
                    val message = remember { mutableStateOf("") }
                    isConnectedHard(matrix.value, verticesNumber.value) {n-> message.value=n}
                    TextButton(onClick = {
                        step.value=Steps.FillMatrix
                        matrix.value = null
                    }) {
                        Text(text="Вернуться")
                    }
                    Text(text = message.value)
                    TextButton(onClick = {
                        step.value=Steps.EnterVerticesNumber
                        vertices.value=""
                        verticesNumber.value=0
                        matrix.value = null
                    }) {
                        Text(text="Завершить")
                    }
                }
            }
        }
    }
}

fun isConnectedHard(matrix: SnapshotStateList<SnapshotStateList<Boolean>>?, size: Int, onSpeak:(text: String)->Unit){
    for(startVertex in 0 ..< size){
        val visited = BooleanArray(size){false}
        dfs(matrix, size, startVertex, visited)

        val allVisited = visited.all{it}
        if(!allVisited){
            onSpeak("Граф не является сильно связанным, так как из вершины ${startVertex+1} не все вершины доступны")
            return
        }
    }
    onSpeak("Граф является сильно связанным")
}

fun dfs(matrix: SnapshotStateList<SnapshotStateList<Boolean>>?, size: Int, startVertex: Int, visited: BooleanArray){
    val stack = ArrayDeque<Int>()
    stack.add(startVertex)
    while(stack.isNotEmpty()){
        val vertex = stack.removeLast()
        if(!visited[vertex]){
            visited[vertex]=true

            for(neighbor in (size-1) downTo 0){
                if(matrix!![vertex][neighbor] && !visited[neighbor]){
                    stack.addLast(neighbor)
                }
            }
        }
    }
}

enum class Steps{
    EnterVerticesNumber, FillMatrix, CountingResults
}