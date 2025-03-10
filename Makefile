TEXFILE = rapport-hamache-sbitre.tex

PDF = $(TEXFILE:.tex=.pdf)

AUXFILES = $(TEXFILE:.tex=.aux) \
           $(TEXFILE:.tex=.log) \
           $(TEXFILE:.tex=.out) \
           $(TEXFILE:.tex=.toc) \
           $(TEXFILE:.tex=.lof) \
           $(TEXFILE:.tex=.lot) \
           $(TEXFILE:.tex=.fls) \
           $(TEXFILE:.tex=.fdb_latexmk) \
           _minted-*

# Commande de compilation
LATEX = pdflatex 

all: $(PDF)

$(PDF): $(TEXFILE)
	$(LATEX) $(TEXFILE)
	$(LATEX) $(TEXFILE) # Si nécessaire, une deuxième passe est effectuée pour mettre à jour les références

# Règle de nettoyage
clean:
	rm -f $(AUXFILES)

# Règle pour nettoyer tout (même le fichier PDF)
clean-all:
	rm -f $(AUXFILES) $(PDF)

.PHONY: all clean clean-all