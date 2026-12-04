$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $doc = $word.Documents.Open("c:\D\ROBERT\Facultate\An 2\S1\P3\Application_Design_Virtual_Wardrobe.docx")
    $pages = $doc.ComputeStatistics(2)
    Write-Output "EXACT_PAGES: $pages"
    $doc.Close([ref]0)
} finally {
    $word.Quit()
}
